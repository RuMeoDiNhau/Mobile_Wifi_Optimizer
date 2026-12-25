# Nhật ký kiểm tra build và kiểm thử tự động

Ngày xác minh gần nhất: **25/12/2026** (môi trường Windows, JDK 17, Gradle 8.9, Android SDK 34, Node.js 24.16.0).

## 1. Kết quả kiểm thử tự động đã thực thi thành công

- **Backend Node.js (`node --test backend/server.test.mjs`):** **2/2 PASS** (khuyến nghị theo nhu cầu/điểm, chặn query sai, xác thực Bearer Token cho `/v1/summary` & `/metrics`, ghi đồng thời và chặn trường nhạy cảm như `ssid`).
- **Landing Page (`node --check docs/landing-page/app.js`):** **PASS**.
- **Android Unit Tests (`.\gradlew.bat --no-daemon :app:testDebugUnitTest`):** **29 test suites / 304 test cases — 304 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED** (đã bổ sung 2 test xác minh cải tiến gợi ý độ trễ TCP khi đồng điểm cao nhất trên Wi-Fi 5GHz trong `HistoryComparisonTest.kt`).
  - Bao gồm 6 suite cốt lõi (`app/src/test/`) và 23 suite hồi quy (`tests/src/test/`), trong đó đã khắc phục hoàn toàn lỗi treo vòng lặp vô hạn ở `LiveRadarLifecycleTest` (30 test) và bổ sung `WloWebServiceTest` (4 test qua loopback `ServerSocket`).
- **Android Lint (`.\gradlew.bat --no-daemon :app:lintDebug`):** **PASS — 0 errors, 14 warnings** (đã khắc phục toàn bộ 68 lỗi trước đó: 12 lỗi domain `device_*` trong backup XML và 56 lỗi xung đột `androidx.fragment:1.0.0`).
- **Android Release Build & Signing (`v1.1.0` tại commit `16a7996`, `-PwloBackendUrl=https://wlo-api.onrender.com`):** **BUILD SUCCESSFUL**.
  - `:app:testReleaseUnitTest` (tại mốc đóng gói pilot `16a7996`): **29/29 suites — 302/302 PASS (0 fail, 0 error)**; sau pilot `P01`, nhánh `main` (`13bde8b`+) bổ sung cải tiến tie-breaker TCP (`HistoryComparison.kt`, +2 unit test → **304/304 PASS**) và nâng timeout `WloWebService.kt` lên 10s cho bản kế tiếp `v1.1.1`.
  - `:app:lintRelease`: **PASS (0 errors)**.
  - Đã `zipalign` + ký số bằng `apksigner` (build-tools `34.0.0`) và xác minh `apksigner verify --min-sdk-version 33`: **Verifies (OK)**.
  - Đầu ra: `release-dist/wifi-location-optimizer-v1.1.0.apk` (11.835.933 bytes / 11,29 MB, `versionName = 1.1.0`, `versionCode = 2`).
  - SHA-256 (Release APK `v1.1.0`): `9605c086e1f646ff38b963b6dfaaf4be2035227564f47474864f840c77e9abfe`.
- **Triển khai công khai:**
  - Backend HTTPS (Render): `https://wlo-api.onrender.com` (`/health` → 200 `{"status":"ok","api":1}`, `/v1/advice?category=GAMING&score=75` → 200, `/metrics` ẩn danh → 401; xác thực Bearer xuất bản chụp UTC tại `report/evidence/monitoring_snapshot.md`).
  - Landing Page (GitHub Pages): `https://rumeodinhau.github.io/Mobile_Wifi_Optimizer/landing-page/` (200 OK).
  - GitHub Release `v1.1.0`: `https://github.com/RuMeoDiNhau/Mobile_Wifi_Optimizer/releases/tag/v1.1.0` (đính kèm `wifi-location-optimizer-v1.1.0.apk`, `SHA256SUMS`, `poster-A0.pdf`).
  - GitHub Actions CI (`Assignment 3 checks` & `pages build and deployment`): **SUCCESS**.

## 2. Trạng thái phát hành và nghiệm thu đã hoàn tất

- Đã phát hành công khai GitHub Release tag `v1.1.0` đính kèm APK đã ký v2/v3, `SHA256SUMS` và `poster-A0.pdf`.
- Đã nghiệm thu 10/10 ca `A01–A10` trên Android 13 (API 33) và thiết bị Android thật (`ANDROID_13.md`), ẩn thông tin mạng riêng trên toàn bộ ảnh chụp (`report/evidence/screenshots/`).
- Đã hoàn tất thử nghiệm với 10 người dùng ngoài nhóm (`P01–P10`, `USER_TEST.md`, `survey.csv`), xuất bản chụp UTC từ Render (`monitoring_snapshot.md`), triển khai cải tiến gợi ý độ trễ TCP khi đồng điểm cao nhất (`HistoryComparison.kt`, +2 unit test) và xuất báo cáo `report/L01_MôBiLe_Legend_report.pdf`.
