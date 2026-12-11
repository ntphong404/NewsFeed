# Đo rút gọn trên máy thứ hai (Redmi Note 13 Pro, màn 120 Hz).
# B0 và ALL, kịch bản S2 (cuộn) và S4 (tìm kiếm), 10 lần lặp, ở 120 Hz; tùy chọn thêm 60 Hz.
#
# Cách chạy (chỉ cắm MỘT điện thoại):
#   powershell -ExecutionPolicy Bypass -File .\redmi_plan.ps1            # chỉ 120 Hz, khoảng 30–40 phút
#   powershell -ExecutionPolicy Bypass -File .\redmi_plan.ps1 -With60    # thêm 60 Hz, thêm khoảng 30–40 phút
param([switch]$With60, [string[]]$Configs = @("B0", "ALL"))

$ErrorActionPreference = "Continue"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
$stamp = Get-Date -Format "yyyyMMdd_HHmm"
$log = Join-Path $root "results\redmi_plan_$stamp.log"
New-Item -ItemType Directory -Force (Join-Path $root "results") | Out-Null
function Log($m) { $l = "{0} {1}" -f (Get-Date -Format HH:mm:ss), $m; Write-Host $l; Add-Content -Path $log -Value $l -Encoding utf8 }
function Sh($c) { (& $adb shell $c 2>$null | Out-String).Trim() }

# ---------- 1. Kiểm tra thiết bị ----------
$devs = @(& $adb devices | Select-String "\tdevice$")
if ($devs.Count -ne 1) { Log "Cần đúng MỘT điện thoại đang kết nối (hiện có $($devs.Count)). Rút Pixel ra rồi chạy lại."; exit 1 }
$info = [ordered]@{
    "Máy"        = Sh "getprop ro.product.marketname"
    "Model"      = Sh "getprop ro.product.model"
    "Chip"       = Sh "getprop ro.soc.model"
    "Hãng chip"  = Sh "getprop ro.soc.manufacturer"
    "Android"    = Sh "getprop ro.build.version.release"
    "SDK"        = Sh "getprop ro.build.version.sdk"
    "Bản ROM"    = Sh "getprop ro.mi.os.version.name"
    "MIUI"       = Sh "getprop ro.miui.ui.version.name"
    "RAM (kB)"   = (Sh "cat /proc/meminfo" | Select-String "MemTotal" | Out-String).Trim()
}
$info.GetEnumerator() | ForEach-Object { Log ("{0}: {1}" -f $_.Key, $_.Value) }
if ([int]$info["SDK"] -lt 31) { Log "Android quá cũ (cần API 31 trở lên)."; exit 1 }

# ---------- 2. Ghi lại cài đặt cũ để trả về sau ----------
$keys = "peak_refresh_rate", "min_refresh_rate", "user_refresh_rate", "miui_refresh_rate", "accelerometer_rotation"
$old = @{}; foreach ($k in $keys) { $old[$k] = Sh "settings get system $k" }
Log ("Cài đặt cũ: " + (($old.GetEnumerator() | ForEach-Object { "$($_.Key)=$($_.Value)" }) -join ", "))

function Get-Hz {
    $d = Sh "dumpsys display"
    $m = [regex]::Match($d, "mActiveRenderFrameRate=([0-9.]+)")
    if ($m.Success) { return [double]$m.Groups[1].Value }
    $m = [regex]::Match($d, "renderFrameRate[ =]+([0-9.]+)")
    if ($m.Success) { return [double]$m.Groups[1].Value }
    $m = [regex]::Match($d, "fps=([0-9.]+)")
    if ($m.Success) { return [double]$m.Groups[1].Value }
    return -1
}
function Set-Hz($hz) {
    # Pixel dùng peak/min_refresh_rate; Xiaomi đọc thêm user_refresh_rate / miui_refresh_rate.
    foreach ($k in "min_refresh_rate", "peak_refresh_rate") { Sh "settings put system $k $hz.0" | Out-Null }
    foreach ($k in "user_refresh_rate", "miui_refresh_rate") { Sh "settings put system $k $hz" | Out-Null }
    Start-Sleep 3
    Sh "input keyevent KEYCODE_WAKEUP" | Out-Null
    Start-Sleep 2
    $now = Get-Hz
    Log "Đặt $hz Hz: máy báo $now Hz"
    if ([math]::Abs($now - $hz) -gt 1) { Log "CẢNH BÁO: tần số quét chưa đúng $hz Hz. Hãy chọn $hz Hz trong Cài đặt → Màn hình → Tốc độ làm mới, rồi chạy lại." }
    return $now
}
function Restore {
    foreach ($k in $keys) {
        if ($old[$k] -eq "null" -or $old[$k] -eq "") { Sh "settings delete system $k" | Out-Null }
        else { Sh "settings put system $k $($old[$k])" | Out-Null }
    }
    Sh "cmd notification set_dnd off" | Out-Null
    Sh "cmd window fixed-to-user-rotation default" | Out-Null
    Sh "cmd window user-rotation free" | Out-Null
    Log "Đã trả tần số quét, xoay màn hình, Không làm phiền về như cũ."
}
function Wait-Cool {
    for ($i = 0; $i -lt 20; $i++) {
        $t = [regex]::Match((Sh "dumpsys thermalservice"), "Thermal Status: (\d)").Groups[1].Value
        $bt = [regex]::Match((Sh "dumpsys battery"), "temperature: (\d+)").Groups[1].Value
        Log "Mức nhiệt $t, pin $([double]$bt / 10) °C"
        if ($t -eq "0" -or $t -eq "") { return }
        Start-Sleep 60
    }
}
function Run-Bench($tag) {
    & (Join-Path $root "run_bench.ps1") -Configs $Configs -Test "s2_flingFeed,s4_typeSearch" -Tag $tag
}

try {
    # ---------- 3. Chuẩn bị ----------
    Sh "cmd notification set_dnd none" | Out-Null
    Sh "settings put system accelerometer_rotation 0" | Out-Null
    Sh "cmd window user-rotation lock 0" | Out-Null
    Sh "cmd window fixed-to-user-rotation enabled" | Out-Null
    Sh "svc power stayon usb" | Out-Null
    Log "Đã bật Không làm phiền, khóa xoay dọc, giữ màn hình sáng khi cắm USB."
    Wait-Cool

    # ---------- 4. Đo ----------
    Set-Hz 120 | Out-Null
    Log "Đo B0 và ALL ở 120 Hz (S2, S4)."
    Run-Bench "redmi_120hz"
    if ($With60) {
        Wait-Cool
        Set-Hz 60 | Out-Null
        Log "Đo B0 và ALL ở 60 Hz (S2, S4)."
        Run-Bench "redmi_60hz"
    }
} finally {
    Restore
    Sh "svc power stayon false" | Out-Null
    Log "Kết thúc. Kết quả nằm trong results\*_redmi_*hz_partial."
}
