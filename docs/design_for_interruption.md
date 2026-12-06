# Design for Interruption — Wi-Fi Location Optimizer (`mobile_wifi_optimizer`)

Tài liệu này hiện thực hóa bài tập **Project Studio: Design for Interruption** kết hợp với khung chọn cơ chế quản lý trạng thái **Choose the Simplest Suitable Mechanism**, áp dụng trực tiếp trên mã nguồn MVP hiện tại của ứng dụng Android **Wi-Fi Location Optimizer**.

---

## 01. Critical User Flow (Existing MVP)

### Luồng trọng yếu được chọn: **One-Tap Wi-Fi Benchmark & Save Spot (`Đo chất lượng mạng 1-Chạm`)**

Đây là luồng nghiệp vụ cốt lõi nhất của MVP, đi xuyên qua cả 3 tầng kiến trúc (**Presentation → Domain → Data/Hardware**), sử dụng tài nguyên hệ thống nhạy cảm với gián đoạn (Wi-Fi Radio, ConnectivityManager callback, TCP Socket, GPS, Coroutine có thời hạn 10 giây) và cập nhật dữ liệu hiển thị đồng thời trên nhiều màn hình.

**Hành trình người dùng trên MVP hiện tại:**
1. **Điểm vào (Entry Points):**
   - Từ `HomeScreen` bấm **"Đo ngay tại đây"** → điều hướng sang `Screen.NetworkMeasure` và gọi `startCurrentNetworkMeasurement()`.
   - Hoặc trực tiếp tại `NetworkMeasureScreen` bấm **"Bắt đầu đo"**.
2. **Kiểm tra điều kiện tiên quyết (Readiness Gate):**
   - `PerformBenchmarkUseCase.readiness()` gọi `benchmarkReadiness(...)` kiểm tra đồng thời: không có phiên đo đang chạy (`!busy`), đã kết nối Wi-Fi, có quyền vị trí chính xác (`ACCESS_FINE_LOCATION` trên API 29+), GPS/Location service đang bật, có `SSID/BSSID` hợp lệ và `RSSI`/`LinkSpeed` hợp lệ.
3. **Thực thi phiên đo có thời hạn (`TOTAL_TIMEOUT_MS = 10_000L`):**
   - `BenchmarkStage.PREPARING` (`0.1f`): Mở `AndroidWifiBenchmarkSession`, đăng ký `ConnectivityManager.NetworkCallback`, chụp snapshot Wi-Fi ban đầu và khởi tạo `BenchmarkNetworkGuard`.
   - `BenchmarkStage.PROBING` (`0.4f`): Tạo TCP socket **bind cứng vào `Network` Wi-Fi** (`network.socketFactory.createSocket()`) để tránh rơi sang 4G/5G và thực hiện 3 lượt đo TCP connect qua `PingTester.batchPing(packetsCount = 3)`.
   - `BenchmarkStage.SCORING` (`0.9f`): Kiểm tra lại tính toàn vẹn mạng (`session.ensureValid()`), chấm điểm theo `UseCaseCategory` (`CalculateScoreUseCase`), gắn `MeasurementContext` (UUID, SSID, BSSID, timestamp, GPS location, networkId).
4. **Hoàn tất & Đồng bộ đa màn hình:**
   - `MeasureViewModel` chuyển trạng thái sang `MeasureStatus.Completed(score)`, ghi nhận tối đa 1 lần (nhờ `recordedIds`) vào `savedSpots`.
   - `AppNavigation` chiếu (project) `savedSpots` ra `HomeScreen`, `WifiMapScreen`, `SavedPlacesScreen` và `ProfileScreen`.

---

## 02. State Inventory & Mechanism Selection

### A. State Inventory (Owner, Lifetime & Recovery)

| State / Resource | Vị trí trong MVP | Owner | Lifetime | Cơ chế phù hợp nhất | Cơ chế Recovery khi bị gián đoạn |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `MeasureUiState.status`, `isBenchmarkRunning`, `selectedCategory` | `MeasureUiState.kt` / `MeasureViewModel.kt` | `MeasureViewModel` | Vòng đời `MainActivity` (sống sót qua config change) | **Explicit state machine** + **Shared state** (`StateFlow`) | `invokeOnCompletion` luôn đặt `isBenchmarkRunning = false` và chuyển `Measuring` → `Cancelled` nếu job bị hủy; cho phép bấm đo lại ngay khi sạch tài nguyên. |
| `benchmarkJob`, `generation`, `recordedIds` | `MeasureViewModel.kt` | `MeasureViewModel` (bảo vệ bởi `synchronized(lock)`) | Vòng đời `MeasureViewModel` | **Explicit state machine** (Concurrency & Idempotency guard) | `generation++` vô hiệu hóa mọi callback/kết quả trễ của lượt đo cũ; `recordedIds` chống ghi trùng kết quả. |
| `MeasureUiState.savedSpots` | `MeasureUiState.kt` / `MeasureViewModel.kt` | `MeasureViewModel` | **Hiện tại:** App session (in-memory)<br>**Mục tiêu:** Survive process death | **Shared state** (hiện tại) + **Persistent storage** (Room/DataStore khi nâng cấp) | Hiện tại giữ được qua xoay màn hình & đổi tab; nếu bị OS Process Death sẽ mất → cần persist xuống Room DB để phục hồi sau khi khởi động lại app. |
| `AndroidWifiBenchmarkSession` (`network`, `guard`, `sockets`, `failure`, `closed`) | `AndroidWifiBenchmarkSession.kt` / `BenchmarkNetworkGuard.kt` | `WifiRepositoryImpl` (scoped trong `withBenchmarkSession`) | 1 lượt đo duy nhất (tối đa 10 giây) | **Explicit state machine** (Fail-closed sticky guard) | `close()` trong `finally` đóng toàn bộ `sockets` và gọi `unregisterNetworkCallback`; mọi biến động mạng (`A → B → A`) đều chốt lỗi (`sticky`) để không trộn dữ liệu bẩn. |
| `LiveRadarUiState` (`radarData`, `selectedNeed`, `wifiAccess`, `observation`, `sampleAgeMs`) | `LiveRadarUiState.kt` / `LiveRadarViewModel.kt` | `LiveRadarViewModel` | Vòng đời `MainActivity` (chỉ stream khi foreground) | **Shared state** + **External source freshness management** | `MainActivity.onStart()` / `onStop()` bật/tắt stream; `onResume()` gọi `refreshHardwareStatus()` để cập nhật ngay khi người dùng quay lại từ Settings. |
| `WifiSnapshotCache` (`generation`, `networkId`, `metric`) | `WifiSnapshotCache.kt` | `WifiScanner` | Phiên đăng ký callback hiện tại | **External source cache** (Generation-gated) | Khi đổi mạng hoặc `reset()`, tăng `generation` và xóa `metric` cũ để tránh đọc nhầm dữ liệu mạng trước đó. |
| `userLocation`, `locationRequest` | `AppNavigation.kt` / `DeviceLocationProvider.kt` | `AppNavigation` + `DeviceLocationProvider` | Foreground (`repeatOnLifecycle(STARTED)`) | **Shared state** (Navigation host) + Lifecycle-aware polling | Khi app xuống background, `finally` gọi `setForeground(false)` để gỡ listener GPS; khi quay lại foreground tự động gọi `refreshUserLocation()`. |
| `inspectedPlace`, `showNotificationsSheet`, `animatedGaugeProgress`, `pulseAlpha` | `AppNavigation.kt` / `NetworkMeasureScreen.kt` | Composable sở hữu trực tiếp | Vòng đời Composition hiện tại | **Local state** (`remember`, `animateFloatAsState`) | Tự reset sạch về mặc định (`null` / `false` / `0f`) khi rời màn hình hoặc recompose sau gián đoạn; không cần lưu bền vững. |

### B. Áp dụng bảng "Choose the Simplest Suitable Mechanism"

| Problem (Vấn đề) | Strategy (Chiến lược đơn giản nhất phù hợp) | Áp dụng cụ thể trong `mobile_wifi_optimizer` |
| :--- | :--- | :--- |
| **One component needs a value** | **Local state** | `animatedGaugeProgress`, `pulseAlpha` trong `NetworkMeasureScreen`; `showNotificationsSheet` trong `AppNavigation`. Không đẩy vào ViewModel để tránh làm phình state chung. |
| **Multiple screens need a value** | **Shared state** | `selectedNeed` (dùng chung ở `Home`, `NetworkMeasure`, `Profile`), `savedSpots` (chiếu ra `Home`, `WifiMap`, `SavedPlaces`, `Profile`) đặt ở `LiveRadarViewModel` và `MeasureViewModel` thông qua `StateFlow`. |
| **State comes from a remote / external source** | **Server-state / External-source management** | Thông số Wi-Fi (`WifiScanner`), GPS (`DeviceLocationProvider`) và độ trễ TCP (`PingTester`) đến từ hệ thống ngoài. Phải quản lý vòng đời đăng ký, độ tươi dữ liệu (`sampleAgeMs`, `RadarObservation.STALE_DATA`), hủy yêu cầu và vô hiệu hóa cache theo `networkId`. |
| **Data must survive restarts** | **Persistent storage** | Danh sách điểm đo đã lưu (`savedSpots`) và tùy chọn nhu cầu người dùng (`selectedNeed`) cần sống sót qua app restart / OS Process Death → cần lưu bằng **Room / DataStore** thay vì chỉ giữ trong RAM. |
| **Operation has complex transitions** | **Explicit state machine** | Quy trình đo 1-Chạm có nhiều pha, điều kiện chặn, hủy giữa chừng, timeout và đổi mạng → dùng sealed interface `MeasureStatus` + `BenchmarkStage` + `BenchmarkReadiness` + `BenchmarkNetworkGuard` + `generation` token thay cho nhiều biến boolean rời rạc. |

> **Nguyên tắc cốt lõi:** *Các chiến lược trên phối hợp cùng nhau. Một global store (như `ViewModel` `StateFlow`) tự nó **không** đảm bảo tính bền vững (**durability** khi process bị hệ điều hành thu hồi) và **không** đảm bảo độ tươi mới (**freshness** của tín hiệu Wi-Fi/GPS/mạng).*

---

## 03. State Transitions (Success, Rejection, Interruption & Recovery)

### A. Sơ đồ chuyển trạng thái (Explicit State Machine)

```mermaid
stateDiagram-v2
    [*] --> Idle

    state "Measuring (isBenchmarkRunning = true)" as Measuring {
        [*] --> PREPARING
        PREPARING --> PROBING : "Session ready & Wi-Fi identity valid"
        PROBING --> SCORING : "3 TCP probes completed"
    }

    Idle --> Failed : "Rejection: readiness() blocked\n(NO_WIFI / PERMISSION / GPS / INVALID)"
    Idle --> Measuring : "startBenchmark() & readiness().canMeasure"

    Measuring --> Measuring : "Rejection: duplicate startBenchmark()\n(ignored while benchmarkJob != null)"

    Measuring --> Completed : "Success: score computed &\nensureActive() + ensureValid() pass"
    Measuring --> Cancelled : "Interruption: leave tab / Back /\nonStop() / cancelBenchmark()"
    Measuring --> Failed : "Interruption: Wi-Fi lost or roamed\n(BenchmarkNetworkGuard sticky fail)"
    Measuring --> Failed : "Interruption: > 10s deadline\n(BenchmarkTimeoutException)"

    Completed --> Idle : "resetMeasureState()"
    Completed --> Measuring : "Recovery/Retry: startBenchmark()"

    Cancelled --> Idle : "resetMeasureState()"
    Cancelled --> Measuring : "Recovery: startBenchmark()\n(after cleanup completes)"

    Failed --> Idle : "resetMeasureState()"
    Failed --> Measuring : "Recovery: fix ReadinessAction &\nstartBenchmark()"
```

### B. Ma trận chuyển trạng thái chi tiết

| Nhánh | Trạng thái đầu | Sự kiện / Tác nhân (Trigger) | Điều kiện bảo vệ (Guard) | Trạng thái đích | Tác dụng phụ & Phục hồi (Side Effects & Recovery) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Success** | `Idle` / `Completed` / `Cancelled` / `Failed` | Người dùng bấm **Bắt đầu đo** | `benchmarkJob == null` và `readiness().canMeasure == true` | `Measuring(PREPARING → PROBING → SCORING)` → `Completed(score)` | `generation++`, chạy `PerformBenchmarkUseCase`, ghi duy nhất 1 `SavedSpotItem` nhờ `recordedIds.add(id)`, `invokeOnCompletion` đặt `benchmarkJob = null`, `isBenchmarkRunning = false`. |
| **Rejection (Busy)** | `Measuring` | Người dùng spam / double-tap nút đo | `benchmarkJob != null` | Giữ nguyên `Measuring` | `startBenchmark()` trả về `false` ngay lập tức; không tạo coroutine hay socket song song. |
| **Rejection (Pre-check)** | `Idle` / `Completed` / `Cancelled` / `Failed` | Bấm đo khi thiếu Wi-Fi / quyền / GPS / SSID bị ẩn | `!readiness().canMeasure` | `Failed(reason.message)` | Hiển thị `MeasurementReadinessNotice` kèm nút hành động `ReadinessAction` (`WIFI_SETTINGS`, `APP_SETTINGS`, `LOCATION_SETTINGS`) để người dùng tự khắc phục. |
| **Interruption (Navigation)** | `Measuring` | Bấm chuyển tab Bottom Bar hoặc bấm System Back rời `NetworkMeasure` | `leavingMeasurement && destination != previousRoute` | `Cancelled` | `AppNavigation` (`OnDestinationChangedListener`) gọi `cancelBenchmark()` → `generation++`, `job.cancel()`, `AndroidWifiBenchmarkSession.close()` đóng toàn bộ socket & hủy callback. |
| **Interruption (Lifecycle)** | `Measuring` | Nhấn Home, chuyển app, có cuộc gọi đến, tắt màn hình, hoặc xoay màn hình | `MainActivity.onStop()` | `Cancelled` | `measureViewModel.cancelBenchmark()` và `liveRadarViewModel.setForeground(false)` dừng toàn bộ đo nền (foreground-only guarantee). |
| **Interruption (Network)** | `Measuring` | Mất Wi-Fi, rơi sang 4G/5G, hoặc roam AP (`A → B → A`) | `BenchmarkNetworkGuard` phát hiện sai `networkId` / `SSID` / `BSSID` | `Failed("Wi-Fi đã mất hoặc thay đổi...")` | `guard.invalidate()` chốt lỗi vĩnh viễn cho phiên đó (`sticky`), đóng ngay mọi socket đang mở (`closeSockets()`) để ngắt `connect()` đang block. |
| **Interruption (Timeout)** | `Measuring` | Mạng treo / packet drop kéo dài | Vượt `TOTAL_TIMEOUT_MS = 10_000L` | `Failed("Phép đo đã hết thời hạn 10 giây...")` | `withTimeoutOrNull` kết thúc, khối `finally` của `withBenchmarkSession` dọn sạch socket và `NetworkCallback`, giải phóng cờ `isBenchmarkRunning`. |
| **Recovery** | `Cancelled` / `Failed` | Quay lại app / khắc phục điều kiện & bấm **Đo lại** | `benchmarkJob == null` và `readiness().canMeasure == true` | `Measuring(PREPARING)` | `MainActivity.onResume()` gọi `refreshHardwareStatus()`; phiên đo mới nhận `runId = ++generation`, tách biệt hoàn toàn với phiên bị gián đoạn trước đó. |

---

## 04. Interruption Test Plan

> **Ghi chú chạy test tự động hiện có:**
> ```powershell
> .\gradlew testDebugUnitTest --no-daemon --tests "com.mobilelegend.wlo.domain.*" --tests "com.mobilelegend.wlo.presentation.*" --tests "com.mobilelegend.wlo.data.*"
> ```

| ID | Scenario (Kịch bản gián đoạn) | Expected Result (Kết quả mong đợi) | Test Steps (Các bước thực hiện) |
| :--- | :--- | :--- | :--- |
| **IT-01** | **Double-tap / Spam nút đo** khi phiên đo đang chạy (`Rejection`) | Chỉ có **1** phiên đo chạy (`benchmarkJob` duy nhất), không mở thêm socket, không ghi trùng 2 bản ghi trong `savedSpots`. | 1. Kết nối Wi-Fi hợp lệ, mở tab **Đo mạng**.<br>2. Nhấn liên tiếp 3–5 lần vào nút **Bắt đầu đo** trong vòng 1 giây.<br>3. Chờ hoàn tất và kiểm tra danh sách lịch sử ở tab **Đã lưu**.<br>4. Xác nhận chỉ có đúng 1 `SavedSpotItem` được thêm mới. |
| **IT-02** | **Thiếu điều kiện tiên quyết** (Tắt Wi-Fi hoặc Tắt GPS / Thu hồi quyền Vị trí chính xác) (`Rejection & Recovery`) | Phép đo bị chặn ngay tại `readiness()`, chuyển sang `Failed` với thông báo đúng nguyên nhân và nút mở Settings tương ứng. Sau khi bật lại và quay về app, nút đo hoạt động bình thường. | 1. Tắt Wi-Fi (hoặc tắt dịch vụ Vị trí / thu hồi quyền Precise Location trong App Settings).<br>2. Mở tab **Đo mạng** và bấm **Bắt đầu đo**.<br>3. Xác nhận hiển thị thông báo lỗi đúng (`NO_WIFI` / `LOCATION_DISABLED` / `PRECISE_LOCATION`) và nút chuyển tới Settings.<br>4. Bấm nút mở Settings, bật lại Wi-Fi/GPS, quay lại app (`onResume` tự gọi `refreshHardwareStatus()`).<br>5. Bấm **Bắt đầu đo** và xác nhận đo thành công. |
| **IT-03** | **Chuyển tab hoặc bấm System Back** giữa lúc đang ở pha `PROBING` (`Navigation Interruption`) | `AppNavigation` gọi `cancelBenchmark()`, trạng thái chuyển `Cancelled`, đóng toàn bộ TCP socket và hủy `NetworkCallback`; không có kết quả muộn nào ghi vào `savedSpots`. | 1. Mở tab **Đo mạng** và bấm **Bắt đầu đo**.<br>2. Ngay khi UI hiện *"Đang thực hiện 3 lượt kết nối TCP..."*, bấm chuyển sang tab **Trang chủ** (hoặc bấm nút Back hệ thống).<br>3. Chờ 5 giây, kiểm tra tab **Đã lưu** (không có bản ghi mới) và quay lại tab **Đo mạng**.<br>4. Xác nhận trạng thái đã dừng sạch (`Cancelled`/sẵn sàng đo lại) và bấm **Bắt đầu đo** chạy thành công lượt mới. |
| **IT-04** | **Đưa app xuống Background / Khóa màn hình / Cuộc gọi đến** trong lúc đang đo (`Lifecycle Interruption`) | `MainActivity.onStop()` hủy phiên đo (`Cancelled`) và dừng `LiveRadarViewModel` + `DeviceLocationProvider` (không chạy ngầm tốn pin/socket). Khi quay lại foreground, app phục hồi radar và cho đo lại sạch sẽ. | 1. Mở tab **Đo mạng**, bấm **Bắt đầu đo**.<br>2. Khi tiến trình đang chạy (`0.1f`–`0.4f`), nhấn nút **Home** của Android (hoặc khóa màn hình).<br>3. Đợi 3 giây rồi mở lại ứng dụng.<br>4. Xác nhận phiên đo cũ đã chuyển sang `Cancelled`, `isBenchmarkRunning == false`, không bị kẹt loading.<br>5. Bấm **Bắt đầu đo** lần nữa và xác nhận hoàn tất bình thường. |
| **IT-05** | **Mất Wi-Fi hoặc đổi mạng / roam AP** giữa lúc đang đo (`Network Interruption`) | `BenchmarkNetworkGuard` kích hoạt sticky invalidation, đóng ngay bound sockets (không fallback sang 4G/5G), chuyển sang `Failed` với thông báo Wi-Fi đã mất/thay đổi. | 1. Kết nối Wi-Fi A (có bật dữ liệu di động 4G/5G song song).<br>2. Bấm **Bắt đầu đo** tại tab **Đo mạng**.<br>3. Trong pha `PROBING`, kéo thanh Quick Settings tắt Wi-Fi (hoặc chuyển sang Wi-Fi B, hoặc ngắt rồi nối lại Wi-Fi A).<br>4. Xác nhận phép đo thất bại nhanh (`Failed`), không chấm điểm bằng 4G/5G và không lưu dữ liệu trộn lẫn.<br>5. Kết nối ổn định lại Wi-Fi A và bấm **Đo lại** để xác nhận phục hồi. |
| **IT-06** | **Mạng treo / Packet blackhole vượt quá 10 giây** (`Timeout Interruption`) | Sau đúng `10_000ms`, `PerformBenchmarkUseCase` ném `BenchmarkTimeoutException`, chuyển sang `Failed`, dọn sạch socket và mở khóa nút đo. | 1. Kết nối tới Wi-Fi không có đường ra internet (hoặc mạng có tường lửa drop TCP SYN không trả RST).<br>2. Bấm **Bắt đầu đo** và bấm giờ.<br>3. Xác nhận sau ~10 giây UI thoát trạng thái `Measuring`, hiển thị *"Phép đo đã hết thời hạn 10 giây..."* và không bị treo vô hạn.<br>4. Chuyển sang Wi-Fi có internet và bấm **Đo lại** để xác nhận không bị kẹt cờ `BUSY`. |
| **IT-07** | **Xoay màn hình (Configuration Change)** khi đang đo và sau khi đo xong (`Config Change Interruption`) | Khi đang đo: `onStop()` hủy sạch phép đo đang chạy (không rò rỉ socket/crash), `savedSpots` trước đó và `selectedNeed` vẫn còn nguyên nhờ `ViewModel`. Sau khi đo xong: xoay màn hình vẫn giữ nguyên kết quả `Completed` và danh sách `savedSpots`. | 1. Thực hiện thành công 1 lượt đo để có ít nhất 1 mục trong `savedSpots`.<br>2. Xoay ngang thiết bị → xác nhận kết quả `Completed` và số lượng điểm đo vẫn giữ nguyên.<br>3. Bấm **Đo lại**, trong lúc đang ở `PROBING` lập tức xoay dọc lại.<br>4. Xác nhận app không crash, phiên đo đang chạy dừng sạch về `Cancelled`, điểm đo ở bước 1 không bị mất. |
| **IT-08** | **OS Process Death** khi app ở nền (`Process Death & Durability Audit`) | Ứng dụng khởi động lại sạch về `Idle` (không crash do null state). **Lưu ý gap hiện tại:** `savedSpots` in-memory sẽ về rỗng — đây là bằng chứng cần bổ sung **Persistent Storage (Room/DataStore)** ở giai đoạn tiếp theo. | 1. Đo thành công 1 điểm Wi-Fi và xác nhận hiển thị ở tab **Đã lưu**.<br>2. Nhấn nút **Home** đưa app xuống nền.<br>3. Chạy lệnh mô phỏng OS kill process:<br>`adb shell am kill com.mobilelegend.wlo`<br>4. Mở lại app từ Recents.<br>5. Xác nhận app mở lên an toàn không crash, `MeasureStatus` về `Idle`, và kiểm tra trạng thái bền vững của `savedSpots` (hiện tại trống; sau khi thêm Room phải phục hồi lại đầy đủ điểm đã lưu). |
