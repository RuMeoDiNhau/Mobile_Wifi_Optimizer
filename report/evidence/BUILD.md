# Nhật ký kiểm tra build và kiểm thử tự động

Ngày xác minh gần nhất: **25/12/2026** (môi trường Windows, JDK 17, Gradle 8.9, Android SDK 34, Node.js 24.16.0).

## 1. Kết quả kiểm thử tự động đã thực thi thành công

- **Backend Node.js (`node --test backend/server.test.mjs`):** **2/2 PASS** (khuyến nghị theo nhu cầu/điểm, chặn query sai, xác thực Bearer Token cho `/v1/summary` & `/metrics`, ghi đồng thời và chặn trường nhạy cảm như `ssid`).
- **Landing Page (`node --check docs/landing-page/app.js`):** **PASS**.
- **Android Unit Tests (`.\gradlew.bat --no-daemon :app:testDebugUnitTest`):** **29 test suites / 304 test cases — 304 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED** (đã bổ sung 2 test xác minh cải tiến gợi ý độ trễ TCP khi đồng điểm cao nhất trên Wi-Fi 5GHz trong `HistoryComparisonTest.kt`).
  - Bao gồm 6 suite cốt lõi (`app/src/test/`) và 23 suite hồi quy (`tests/src/test/`), trong đó đã khắc phục hoàn toàn lỗi treo vòng lặp vô hạn ở `LiveRadarLifecycleTest` (30 test) và bổ sung `WloWebServiceTest` (4 test qua loopback `ServerSocket`).
- **Android Lint (`.\gradlew.bat --no-daemon :app:lintDebug`):** **PASS — 0 errors, 14 warnings** (đã khắc phục toàn bộ 68 lỗi trước đó: 12 lỗi domain `device_*` trong backup XML và 56 lỗi xung đột `androidx.fragment:1.0.0`).
- **Android Release Build & Signing (`-PwloBackendUrl=https://wlo-api.onrender.com`):** **BUILD SUCCESSFUL**.
  - `:app:testReleaseUnitTest`: **29/29 suites — 302/302 PASS (0 fail, 0 error)**.
  - `:app:lintRelease`: **PASS (0 errors)**.
  - Đã `zipalign` + ký số bằng `apksigner` (build-tools `34.0.0`) và xác minh `apksigner verify --min-sdk-version 33`: **Verifies (OK)**.
  - Đầu ra: `release-dist/wifi-location-optimizer-v1.1.0.apk` (11.835.933 bytes / 11,29 MB, `versionName = 1.1.0`, `versionCode = 2`).
  - SHA-256 (Release APK `v1.1.0`): `9605c086e1f646ff38b963b6dfaaf4be2035227564f47474864f840c77e9abfe`.
- **Triển khai công khai:**
  - Backend HTTPS (Render): `https://wlo-api.onrender.com` (`/health` → 200 `{"status":"ok","api":1}`, `/v1/advice?category=GAMING&score=75` → 200, `/metrics` ẩn danh → 401).
  - Landing Page (GitHub Pages): `https://rumeodinhau.github.io/Mobile_Wifi_Optimizer/landing-page/` (200 OK).
  - GitHub Actions CI (`Assignment 3 checks` trên commit `c9e5ddf`): **SUCCESS**.

## 2. Hạng mục còn chờ nhóm hoàn tất trước khi nộp

- Tạo GitHub Release tag `v1.1.0` và đính kèm 3 tệp trong `release-dist/`: `wifi-location-optimizer-v1.1.0.apk`, `SHA256SUMS`, `poster-A0.pdf`.
- Tải APK `v1.1.0` từ link công khai, kiểm thử thực tế 10 ca A01–A10 trên Android 13 (API 33) vào `ANDROID_13.md` và chụp ảnh màn hình thật.
- Tiến hành thử nghiệm với ít nhất 5 người dùng ngoài nhóm (`USER_TEST.md`, `survey.csv`), thu dữ liệu `/v1/summary` & `/metrics` thật kèm mốc UTC và triển khai 1 cải tiến từ phản hồi.
