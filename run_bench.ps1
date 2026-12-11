# Chạy lần lượt các cấu hình đo và gom file JSON kết quả vào thư mục results\
# Ví dụ:
#   .\run_bench.ps1                                   # mọi cấu hình, partial, 10 lần lặp
#   .\run_bench.ps1 -Configs B0,ALL -Iterations 5
#   .\run_bench.ps1 -Configs B0,ALL -Compilation none -Tag 90hz_none
#   .\run_bench.ps1 -Configs B0 -Test s2_flingFeed
#   .\run_bench.ps1 -Configs B0_end -RunDir results\...   # đo lại B0 cuối đợt (đối chứng nhiệt), lưu B0_end.json
#   .\run_bench.ps1 -RunDir results\...                   # chạy tiếp vào thư mục cũ, bỏ qua cấu hình đã có
param(
    [string[]]$Configs = @("B0","T1","T1A","T1B","T2","T3","T4","T5","T6","T7","ALL",
                           "ALL-T1","ALL-T2","ALL-T3","ALL-T4","ALL-T5","ALL-T6","ALL-T7"),
    [ValidateSet("none","partial","full")][string]$Compilation = "partial",
    [int]$Iterations = 10,
    [string]$Test = "",          # để trống = chạy cả 5 kịch bản; hoặc tên hàm, ví dụ s2_flingFeed
    [string]$Tag = "",           # nhãn thêm vào tên thư mục, ví dụ 60hz / 90hz
    [string]$RunDir = "",        # chạy tiếp vào thư mục có sẵn
    [int]$Retries = 1,           # số lần chạy lại một cấu hình khi lỗi
    [int]$WaitDeviceMin = 30     # chờ điện thoại kết nối lại tối đa bao nhiêu phút
)

$ErrorActionPreference = "Continue"   # Gradle in cảnh báo ra stderr, không được coi là lỗi
$root = $PSScriptRoot
$adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
$outBase = Join-Path $root "benchmark\build\outputs\connected_android_test_additional_output"
$resBase = Join-Path $root "benchmark\build\outputs\androidTest-results"
if ($RunDir) {
    $runDir = if ([System.IO.Path]::IsPathRooted($RunDir)) { $RunDir } else { Join-Path $root $RunDir }
} else {
    $stamp = Get-Date -Format "yyyyMMdd_HHmm"
    $runDir = Join-Path $root ("results\" + $stamp + $(if ($Tag) { "_$Tag" } else { "" }) + "_$Compilation")
}
New-Item -ItemType Directory -Force $runDir | Out-Null
$log = Join-Path $runDir "run.log"

function Write-Log($msg) {
    $line = "$(Get-Date -Format 'HH:mm:ss') $msg"
    Write-Host $line
    Add-Content -Path $log -Value $line -Encoding utf8
}

function Wait-Device {
    $deadline = (Get-Date).AddMinutes($WaitDeviceMin)
    while ((Get-Date) -lt $deadline) {
        $state = (& $adb get-state 2>$null)
        if ($state -eq "device") { return $true }
        Write-Log "Không thấy điện thoại, chờ kết nối lại..."
        Start-Sleep -Seconds 30
    }
    return $false
}

function Save-Outputs($name, $attempt) {
    # Luôn giữ log và báo cáo test, kể cả khi lỗi, để biết vì sao hỏng.
    $logDir = Join-Path $runDir "logs_$name"
    New-Item -ItemType Directory -Force $logDir | Out-Null
    if (Test-Path $resBase) {
        Get-ChildItem $resBase -Recurse -File -Include *.xml, logcat-*.txt |
            ForEach-Object { Copy-Item $_.FullName (Join-Path $logDir ("try$attempt" + "_" + $_.Name)) }
    }
    $json = Get-ChildItem $outBase -Recurse -Filter "*benchmarkData.json" -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($json) {
        Copy-Item $json.FullName (Join-Path $runDir "$name.json")
        $traceDir = Join-Path $runDir "traces_$name"
        New-Item -ItemType Directory -Force $traceDir | Out-Null
        Get-ChildItem $outBase -Recurse -Filter "*.perfetto-trace" | Copy-Item -Destination $traceDir
        return $true
    }
    return $false
}

foreach ($cfg in $Configs) {
    $flags = $cfg.Split("_")[0]          # "B0_end" -> cờ B0, lưu tên B0_end
    $marker = Join-Path $runDir "$cfg.partial"
    if ((Test-Path (Join-Path $runDir "$cfg.json")) -and -not (Test-Path $marker)) {
        Write-Log "Bỏ qua $cfg (đã có kết quả)"; continue
    }
    for ($attempt = 1; $attempt -le 1 + $Retries; $attempt++) {
        if (-not (Wait-Device)) { Write-Log "Điện thoại không kết nối lại sau $WaitDeviceMin phút, dừng."; exit 1 }
        Write-Log "=== Cấu hình $cfg (cờ $flags, $Compilation, $Iterations lần, lần thử $attempt) ==="
        foreach ($d in @($outBase, $resBase)) { if (Test-Path $d) { Remove-Item -Recurse -Force $d } }

        $gradleArgs = @(
            ":benchmark:connectedBenchmarkAndroidTest",
            "-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark",
            "-Pandroid.testInstrumentationRunnerArguments.flags=$flags",
            "-Pandroid.testInstrumentationRunnerArguments.compilation=$Compilation",
            "-Pandroid.testInstrumentationRunnerArguments.iterations=$Iterations"
        )
        if ($Test) {
            # Cho phép nhiều kịch bản, cách nhau bằng dấu phẩy: s2_flingFeed,s4_typeSearch
            $cls = ($Test.Split(",") | ForEach-Object { "vn.edu.kma.newsfeed.benchmark.FeedBenchmarks#" + $_.Trim() }) -join ","
            $gradleArgs += "-Pandroid.testInstrumentationRunnerArguments.class=$cls"
        }
        & (Join-Path $root "gradlew.bat") @gradleArgs
        $ok = ($LASTEXITCODE -eq 0)
        $hasJson = Save-Outputs $cfg $attempt
        if ($ok -and $hasJson) {
            if (Test-Path $marker) { Remove-Item $marker }
            Write-Log "Xong $cfg"
            break
        }
        if ($hasJson) { Set-Content $marker "Có test lỗi, JSON chỉ gồm các kịch bản chạy được." -Encoding utf8 }
        Write-Log "Cấu hình $cfg lỗi (lần thử $attempt). Xem logs_$cfg"
    }
}

Write-Log "Xong. Kết quả ở $runDir"
Write-Host "Tổng hợp: python summarize.py `"$runDir`""
