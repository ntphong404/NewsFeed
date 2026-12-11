# NewsFeed: ứng dụng thử nghiệm cho đề tài tối ưu hiển thị Jetpack Compose

Ứng dụng bảng tin có sẵn 9 lỗi hiệu năng (L1–L9), mỗi lỗi bật/tắt được bằng một cờ kỹ thuật T1–T7 (T8 Baseline Profile, T9 R8 nằm ở bước build). Cấu hình **B0** là bản chưa tối ưu, **ALL** là bản bật mọi kỹ thuật.

| Cờ | Lỗi được sửa | Vị trí chính |
|---|---|---|
| T1A | Kiểu `PostUi` không ổn định (`List<String>`), bọc bằng `StablePostUi` | `ui/PostUi.kt`, `ui/feed/FeedItems.kt` |
| T1B | Bấm thích dựng lại toàn bộ danh sách, chỉ thay phần tử bị đổi | `ui/FeedViewModel.kt` (`onLike`) |
| T2 | Header đọc offset trong composition (`Modifier.offset`), chuyển sang `graphicsLayer {}` | `ui/feed/FeedScreen.kt` |
| T3 | Lọc/sắp xếp trong composition, nút "lên đầu" đọc trạng thái cuộn trực tiếp | `FeedScreen.kt`, `FeedViewModel.visiblePosts` |
| T4 | `LazyColumn` không có `key`/`contentType` | `FeedScreen.kt` (`FeedList`) |
| T5 | Giải mã ảnh full-size bằng `BitmapFactory`, chuyển sang Coil đúng kích thước + prefetch | `ui/components/PostImage.kt` |
| T6 | Nền chồng nhiều lớp, `Modifier.alpha` gây lớp offscreen | `FeedItems.kt`, `MainActivity.kt` |
| T7 | Đọc/parse JSON và định dạng thời gian trên luồng chính | `data/PostRepository.kt`, `data/TimeLabels.kt` |
| T8 | Baseline Profile | `benchmark/.../BaselineProfileGenerator.kt` |
| T9 | R8 (đã bật trong build type `release`/`benchmark`) | `app/build.gradle.kts` |

Cú pháp cấu hình: `B0`, `ALL`, `T2`, `T1,T5` (T1 = T1A + T1B), `ALL-T3` (bật hết trừ T3, dùng cho ablation).

## 1. Chạy ứng dụng

Yêu cầu Android 12 (API 31) trở lên. Số liệu chỉ đo trên máy thật (Pixel 7, Android 16). Máy ảo Android 9 không cài được vì `minSdk = 31`.

```powershell
.\gradlew :app:installBenchmark
```

```powershell
adb shell am start -n vn.edu.kma.newsfeed/.MainActivity --es flags B0
```

Đổi cấu hình ngay trong app: **nhấn giữ chữ "NewsFeed"** trên đầu trang để mở bảng cờ, gạt các công tắc rồi bấm *Áp dụng*. Activity sẽ khởi động lại với cấu hình mới, nhãn cấu hình hiện ở dòng ngày tháng.

Nên dùng build type `benchmark` (release + R8, ký bằng khóa debug, có `profileable`). Bản `debug` chạy chậm hơn nhiều và không đại diện cho người dùng thật.

## 2. Chuẩn bị máy trước khi đo

1. Tắt Tiết kiệm pin, rút sạc, để máy nguội (không đo ngay sau khi chơi game hay sạc nhanh).
2. Bật chế độ máy bay hoặc tắt đồng bộ nền; đóng các ứng dụng có bong bóng nổi (Zalo, Messenger).
3. Cố định tần số quét. Pixel 7 có 60 Hz và 90 Hz:
   - Cách 1: *Cài đặt → Hiển thị → Smooth Display* (bật = tối đa 90 Hz, tắt = 60 Hz). **Không dùng Tiết kiệm pin để hạ về 60 Hz**: chế độ này còn hạ xung CPU/GPU, số liệu 60 Hz sẽ lẫn cả ảnh hưởng của việc bóp hiệu năng.
   - Tắt lớp "Hiển thị tốc độ làm mới" trong Tùy chọn nhà phát triển khi đo thật, vì nó là một lớp phủ hệ thống vẽ đè lên màn hình.
   - Cách 2 qua adb (khóa cứng một mức):

```powershell
adb shell settings put system min_refresh_rate 90.0; adb shell settings put system peak_refresh_rate 90.0
```

```powershell
adb shell settings put system min_refresh_rate 60.0; adb shell settings put system peak_refresh_rate 60.0
```

   Kiểm tra mức đang dùng:

```powershell
adb shell dumpsys display | Select-String "mActiveSfDisplayMode|renderFrameRate"
```

   Lưu ý ngân sách khung: 16,67 ms ở 60 Hz và 11,11 ms ở 90 Hz. `frameOverrunMs` đã tính theo hạn chót thực tế nên so sánh được giữa hai mức.

## 3. Chạy benchmark

Năm kịch bản nằm trong `benchmark/src/main/java/.../FeedBenchmarks.kt`:

| Hàm | Kịch bản | Chỉ số |
|---|---|---|
| `s1_coldStartup` | S1 khởi động lạnh | `timeToInitialDisplayMs`, `NF_ParseJson` |
| `s2_flingFeed` | S2 cuộn nhanh 5 xuống 5 lên | `frameOverrunMs`, `frameDurationCpuMs`, số lần recompose thẻ, thời gian decode ảnh |
| `s3_slowScrollHeader` | S3 cuộn chậm, header co giãn | khung hình, recompose, số lần lọc |
| `s4_typeSearch` | S4 gõ "thị trường" | khung hình, số lần và tổng thời gian lọc |
| `s5_tapLikes` | S5 bấm thích 10 lần | khung hình, số lần recompose thẻ |

### Chạy hàng loạt bằng script

```powershell
.\run_bench.ps1 -Tag 90hz
```

Các tham số thường dùng:

| Tham số | Mặc định | Ý nghĩa |
|---|---|---|
| `-Configs` | B0, T1, T1A, T1B, T2–T7, ALL, ALL-T1…ALL-T7 | danh sách cấu hình |
| `-Compilation` | `partial` | `none` (chỉ JIT), `partial` (dùng Baseline Profile nếu có), `full` (AOT toàn bộ) |
| `-Iterations` | 10 | số lần lặp mỗi kịch bản |
| `-Test` | (cả 5) | chỉ chạy một hàm, ví dụ `s2_flingFeed` |
| `-Tag` | (trống) | nhãn cho thư mục kết quả, ví dụ `60hz` |

Ví dụ chạy nhanh để thử:

```powershell
.\run_bench.ps1 -Configs B0,ALL -Iterations 3 -Test s2_flingFeed -Tag thu
```

Toàn bộ 18 cấu hình × 5 kịch bản × 10 lần mất khoảng 2–3 giờ. Nên chạy theo từng nhóm (`B0` + từng `Tx`, rồi `ALL` + các `ALL-Tx`).

Mỗi lần chạy tạo thư mục `results\<ngày_giờ>_<tag>_<compilation>\` gồm `<cấu hình>.json` và `traces_<cấu hình>\*.perfetto-trace`. Trace mở bằng https://ui.perfetto.dev để xem FrameTimeline, các lát `NF_*` và `Recomposer`.

### Chạy thủ công một lệnh Gradle

```powershell
.\gradlew :benchmark:connectedBenchmarkAndroidTest "-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark" "-Pandroid.testInstrumentationRunnerArguments.flags=ALL-T3" "-Pandroid.testInstrumentationRunnerArguments.compilation=partial" "-Pandroid.testInstrumentationRunnerArguments.iterations=10"
```

File JSON gốc nằm ở `benchmark\build\outputs\connected_android_test_additional_output\benchmark\connected\<tên máy>\`. Thư mục này bị xóa mỗi lần chạy, nên script mới chép kết quả sang `results\`.

## 4. Tổng hợp số liệu

```powershell
python summarize.py results\20261207_2000_90hz_partial
```

Gộp hai thư mục 60 Hz và 90 Hz vào một bảng (tên cấu hình sẽ có hậu tố `@<thư mục>`):

```powershell
python summarize.py results\..._60hz_partial results\..._90hz_partial
```

Script ghi `summary.csv` và `summary.md` vào thư mục đầu tiên. Với mỗi kịch bản, script tính:

- P50/P90/P95/P99 của `frameOverrunMs` (gộp mọi khung của mọi lần lặp; âm = xong trước hạn chót).
- **Jank %** = tỉ lệ khung có `frameOverrunMs > 0`.
- **p (so B0)**: kiểm định Mann–Whitney U hai phía giữa phân phối overrun của cấu hình đó và B0.
- Trung vị các chỉ số trace (`NF_RC_PostCardCount`, `NF_FilterSortSumMs`, `NF_DecodeFullSizeSumMs`, `timeToInitialDisplayMs`…).

Chỉ cần Python chuẩn, không phải cài thêm thư viện.

## 5. Sinh Baseline Profile (T8)

```powershell
.\gradlew :benchmark:connectedBenchmarkAndroidTest "-Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=BaselineProfile"
```

Sau khi chạy xong, tìm file `BaselineProfileGenerator_generate-startup-prof.txt` (vì bật `includeInStartupProfile`, thư viện chỉ ghi file này và nó dùng luôn làm Baseline Profile) trong `benchmark\build\outputs\connected_android_test_additional_output\` và chép thành `app\src\main\baseline-prof.txt`:

```powershell
Get-ChildItem benchmark\build\outputs\connected_android_test_additional_output -Recurse -Filter "BaselineProfileGenerator_generate-startup-prof.txt" | Select-Object -First 1 | Copy-Item -Destination app\src\main\baseline-prof.txt
```

Build lại rồi so sánh S1 và S2 với ba chế độ:

```powershell
.\run_bench.ps1 -Configs ALL -Compilation none -Tag t8
```

```powershell
.\run_bench.ps1 -Configs ALL -Compilation partial -Tag t8
```

```powershell
.\run_bench.ps1 -Configs ALL -Compilation full -Tag t8
```

`none` là trạng thái chỉ có JIT (chưa có hồ sơ). `partial` là trạng thái người dùng nhận được khi cài từ Play Store có Baseline Profile. `full` là mức trần lý thuyết.

## 6. Xem báo cáo của Compose Compiler (T1)

```powershell
.\gradlew :app:assembleRelease
```

Báo cáo nằm ở `app\build\compose_compiler\`. File `app-classes.txt` cho biết `PostUi` là `unstable` (do `List<String>`), còn `app-composables.txt` cho biết hàm nào `restartable`/`skippable`. Với Kotlin 2.x, Strong Skipping bật mặc định nên `FeedItem` vẫn `skippable` dù tham số không ổn định. Khi đó Compose so sánh tham số bằng `===`, và T1B (giữ nguyên đối tượng không đổi) mới là thứ quyết định thẻ có được bỏ qua hay không.

## Cấu trúc thư mục

```
app/                   ứng dụng (vn.edu.kma.newsfeed)
  OptFlags.kt          cờ T1–T7, phân tích cú pháp "ALL-T3"
  data/                Post, PostRepository (L7/T7), TimeLabels
  ui/feed/             FeedScreen, FeedItems, FeedHeader, ConfigSheet
  ui/detail/           màn chi tiết
  ui/components/       PostImage (L5/T5), Icons, RecomposeMarker
  assets/              posts.json, images/img_01..50.jpg
benchmark/             Macrobenchmark S1–S5 + BaselineProfileGenerator
run_bench.ps1          chạy hàng loạt cấu hình
summarize.py           tổng hợp JSON thành bảng
results/               kết quả đo (tạo khi chạy)
```
