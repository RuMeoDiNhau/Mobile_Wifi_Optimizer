# Wi-Fi Location Optimizer (WLO) - Android App

Ứng dụng di động hỗ trợ đo lường, tối ưu hóa vị trí bắt sóng Wi-Fi thời gian thực theo nhu cầu cá nhân (Gaming, Download học tập, Video Call) dành cho sinh viên.

**Môn học:** Phát triển Ứng dụng trên Thiết bị Di động

## Assignment 3 — Build, Kiểm Thử và Triển Khai

Mở thư mục gốc bằng Android Studio (JDK 17, Android SDK 34), chạy Gradle Sync rồi chạy cấu hình `app`.

```powershell
# Chạy toàn bộ unit test Android (app/src/test + tests/src/test)
.\gradlew.bat --no-daemon :app:testDebugUnitTest

# Kiểm tra Android Lint
.\gradlew.bat --no-daemon :app:lintDebug

# Build APK Debug
.\gradlew.bat --no-daemon :app:assembleDebug

# Build APK Release có tích hợp Backend HTTPS
.\gradlew.bat --no-daemon -PwloBackendUrl=https://wlo-api.onrender.com :app:assembleRelease

# Chạy kiểm thử tự động Backend Node.js 24
node --test backend/server.test.mjs
```

- [Báo cáo, poster A0 và checklist phát hành](report/SUBMISSION.md)
- [Backend Node.js và giám sát Prometheus](backend/README.md)
- [Đặc tả OpenAPI 3.0 của Backend thực tế](swagger.yaml)
- [Landing page sản phẩm](docs/landing-page/index.html)
- [Khai báo sử dụng AI](AI_ASSISTANCE.md)

---

## 🌟 Tính Năng Cốt Lõi (MVP Features)

1. **Live Wi-Fi Radar (La bàn Sóng Thời Gian Thực):**
   * Tab Đo hiển thị cường độ tín hiệu khi có mẫu Wi-Fi hợp lệ. Tần suất mẫu phụ thuộc Android và thiết bị.
2. **One-Tap Benchmark (Kiểm định Nhu cầu 1-Chạm):**
   * Khi tìm được vị trí ưng ý, người dùng chọn mục đích sử dụng (**Gaming**, **Study/Download**, **Video Call**) và bấm kiểm tra.
   * Một lượt đo có tối đa 10 giây, thực hiện 3 lần thử mở kết nối TCP tới `1.1.1.1:53` và đọc RSSI cùng tốc độ liên kết Wi-Fi.
3. **Scoring Engine (Thuật toán Chuẩn hóa & Chấm điểm 0 - 100):**
   * Áp dụng công thức chuẩn hóa các thông số thô và nhân bộ trọng số riêng cho từng Use Case.
   * Tự động đưa ra lời nhận xét và khuyến nghị thông minh.
4. **Session History & Comparison (So Sánh Vị Trí Trong Phiên):**
   * Lượt đo và dấu yêu thích lưu trong phiên. Bảng so sánh xếp kết quả theo từng nhu cầu sử dụng.
5. **Smart Permission & GPS Handler:**
   * Tự động phát hiện thiếu quyền vị trí hoặc dịch vụ GPS đang tắt, cung cấp nút 1-chạm đưa thẳng vào Cài đặt hệ thống.

---

## 🛠️ Công Nghệ & Kiến Trúc (Tech Stack)

* **Ngôn ngữ:** Kotlin 1.9+
* **UI Framework:** Jetpack Compose (Material 3)
* **Kiến trúc:** Clean Architecture + MVVM
  * `core/`: Xử lý quyền vị trí (`PermissionHelper`), đo độ trễ TCP Socket (`PingTester`).
  * `data/`: Cảm biến đọc sóng đa phiên bản Android 11 & 12+ (`WifiScanner`), `WifiRepositoryImpl`.
  * `domain/`: Scoring Engine (`CalculateScoreUseCase`), Live Stream (`StreamLiveWifiUseCase`), Benchmark (`PerformBenchmarkUseCase`).
  * `presentation/`: Compose, ViewModel, điều hướng và lịch sử (`NetworkMeasureScreen`, `SavedPlacesScreen`, `WifiMapScreen`).
* **Bất đồng bộ:** Kotlin Coroutines & Flow (`Dispatchers.IO` cho phần cứng/mạng, `Dispatchers.Main` cho UI).

---

## 📂 Cấu Trúc Mã Nguồn

```text
Mobile_Wifi_Optimizer/
├── app/src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   ├── res/ (drawable/ic_launcher_*, mipmap-anydpi-v26/, xml/backup_rules.xml, xml/data_extraction_rules.xml)
│   │   └── java/com/mobilelegend/wlo/
│   │       ├── MainActivity.kt
│   │       ├── core/
│   │       │   ├── network/ (PingTester.kt, BenchmarkNetworkGuard.kt)
│   │       │   └── permissions/ (PermissionHelper.kt)
│   │       ├── data/
│   │       │   ├── model/ (WifiMetric.kt, PingResult.kt)
│   │       │   ├── repository_impl/ (WifiRepositoryImpl.kt, WloWebService.kt)
│   │       │   └── sensor/ (WifiScanner.kt, AndroidWifiBenchmarkSession.kt, DeviceLocationProvider.kt, ReverseGeocoder.kt, ...)
│   │       ├── domain/
│   │       │   ├── model/ (LocationScore.kt, UseCaseCategory.kt, UseCaseWeight.kt, LiveRadarData.kt, BenchmarkReadiness.kt, ...)
│   │       │   ├── repository/ (WifiRepository.kt, WifiBenchmarkSession.kt)
│   │       │   └── usecase/ (CalculateScoreUseCase.kt, StreamLiveWifiUseCase.kt, PerformBenchmarkUseCase.kt)
│   │       └── presentation/
│   │           ├── components/ (CommonUiComponents.kt, PermissionBanner.kt, MeasuredWifiPlace.kt, ...)
│   │           ├── home/ (HomeScreen.kt, HomeRecommendations.kt)
│   │           ├── live_radar/ (LiveRadarViewModel.kt, LiveRadarUiState.kt)
│   │           ├── map/ (WifiMapScreen.kt, MapContent.kt, MapMarkerDrawables.kt, MapVisualConfig.kt)
│   │           ├── measure_and_result/ (NetworkMeasureScreen.kt, MeasureViewModel.kt, SessionHistoryBottomSheetContent.kt, ...)
│   │           ├── navigation/ (AppNavigation.kt, Screen.kt, SelectedMeasurement.kt)
│   │           ├── profile/ (ProfileScreen.kt)
│   │           ├── saved/ (SavedPlacesScreen.kt, SavedPlacesContent.kt)
│   │           └── theme/ (Color.kt, Theme.kt, Type.kt)
│   └── test/java/com/mobilelegend/wlo/ (6 unit test suites cốt lõi)
├── tests/src/test/kotlin/com/mobilelegend/wlo/regression/ (23 regression & web-service test suites)
├── backend/ (server.mjs, server.test.mjs, Dockerfile, monitoring/prometheus.yml)
├── docs/ (landing-page/, behance-case-study/, architecture.md, WIKI.md, USER_GUIDE.md)
├── report/ (main.tex, content/, evidence/, poster.py, poster-A0.pdf)
└── .github/workflows/ (assignment3-ci.yml, assignment3-release.yml, assignment3-pages.yml)
```

---

## 📚 Tài Liệu Dự Án (Documentation)

Toàn bộ tài liệu chi tiết của dự án được lưu trữ quy củ trong thư mục [`docs/`](docs/):

### 🚀 Hướng Dẫn & Báo Cáo
* 📖 [USER_GUIDE.md](docs/USER_GUIDE.md): Hướng dẫn cài đặt, thiết lập quyền và sử dụng ứng dụng.
* 🌐 [WIKI.md](docs/WIKI.md): Toàn văn tài liệu GitHub Wiki đồ án môn học (12 chương hoàn chỉnh).
* 📑 [Báo Cáo Đồ Án (PDF)](docs/reports/report.pdf): Báo cáo đề cương và đề tài gốc.

### 🏛️ Kiến Trúc & Thiết Kế
* 🏛️ [architecture.md](docs/architecture.md): Sơ đồ luồng hệ thống tương tác bằng Mermaid và hình ảnh trực quan.
* 📜 [swagger.yaml](docs/swagger.yaml) / [swagger.json](docs/swagger.json): Đặc tả Swagger / OpenAPI 3.0 RESTful API của hệ thống.
* 📂 [project_structure.md](docs/project_structure.md): Chi tiết cấu trúc thư mục, trách nhiệm module theo Clean Architecture.
* 🌟 [features_docs.md](docs/features_docs.md): Đặc tả chi tiết các tính năng cốt lõi (Live Radar, 1-Tap Benchmark, Scoring Engine).
* 🗄️ [data_schema.md](docs/data_schema.md): Đặc tả lược đồ dữ liệu và mô hình Domain/Data.

### 🛠️ Kỹ Thuật & Triển Khai
* 📝 [implementation_plan.md](docs/implementation_plan.md): Lộ trình 5 bước triển khai ứng dụng.
* 📐 [implementation_notes.md](docs/implementation_notes.md): 5 lưu ý kỹ thuật trọng yếu và công thức chuẩn hóa điểm số.

### 🧪 Kiểm Thử & Đảm Bảo Chất Lượng
* 📋 [test_specifications.md](docs/test_specifications.md): Bảng đặc tả Test Matrix (Unit Tests & Edge Cases).
* ✅ [testing_and_verification_guide.md](docs/testing_and_verification_guide.md): Hướng dẫn chạy kiểm thử trên Android Studio và máy thật.

