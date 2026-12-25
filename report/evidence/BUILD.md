# Nhật ký kiểm tra build và kiểm thử tự động

Ngày xác minh gần nhất: **25/12/2026** (môi trường Windows, JDK 17, Gradle 8.9, Android SDK 34, Node.js 24.16.0).

## 1. Kết quả kiểm thử tự động đã thực thi thành công

- **Backend Node.js (`node --test backend/server.test.mjs`):** **2/2 PASS** (khuyến nghị theo nhu cầu/điểm, chặn query sai, xác thực Bearer Token cho `/v1/summary` & `/metrics`, ghi đồng thời và chặn trường nhạy cảm như `ssid`).
- **Landing Page (`node --check docs/landing-page/app.js`):** **PASS**.
- **Android Unit Tests (`.\gradlew.bat --no-daemon :app:testDebugUnitTest`):** **29 test suites / 302 test cases — 302 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED**.
  - Bao gồm 6 suite cốt lõi (`app/src/test/`) và 23 suite hồi quy (`tests/src/test/`), trong đó đã khắc phục hoàn toàn lỗi treo vòng lặp vô hạn ở `LiveRadarLifecycleTest` (30 test) và bổ sung `WloWebServiceTest` (4 test qua loopback `ServerSocket`).
- **Android Lint (`.\gradlew.bat --no-daemon :app:lintDebug`):** **PASS — 0 errors, 14 warnings** (đã khắc phục toàn bộ 68 lỗi trước đó: 12 lỗi domain `device_*` trong backup XML và 56 lỗi xung đột `androidx.fragment:1.0.0`).
- **Android Build (`.\gradlew.bat --no-daemon :app:assembleDebug`):** **BUILD SUCCESSFUL**.
  - Đầu ra: `app/build/outputs/apk/debug/app-debug.apk` (17.461.071 bytes / 16,65 MB, `versionName = 1.1.0`, `versionCode = 2`).
  - SHA-256 (debug APK nội bộ): `77750A9A86520865CE9B889233C8D56A211490B25F0D2439ADAC8D6EA7E98461`.

## 2. Hạng mục còn chờ nhóm hoàn tất trước khi nộp

- Triển khai `backend/Dockerfile` lên máy chủ HTTPS công khai và cấu hình biến `WLO_BACKEND_URL`.
- Commit, merge nhánh `feature/wifi-testing` vào `main`, push lên GitHub để chạy workflow **Assignment 3 checks**, **Build signed APK** và **Publish WLO landing page**.
- Tải APK bản Release đã ký (`v1.1.0`), kiểm thử thực tế 10 ca A01–A10 trên Android 13 (API 33) vào `ANDROID_13.md` và chụp ảnh màn hình thật.
- Tiến hành thử nghiệm với ít nhất 5 người dùng ngoài nhóm (`USER_TEST.md`, `survey.csv`) và thu dữ liệu Prometheus thật kèm mốc UTC.
