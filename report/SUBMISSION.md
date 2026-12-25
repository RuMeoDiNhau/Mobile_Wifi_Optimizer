# Hoàn thiện BTL3

## Tệp đã chuẩn bị

- `main.tex` và `content/` là mã nguồn bản báo cáo. Kết quả khảo sát nằm ở `content/05-evaluation.tex`. Kết quả build ngắn nằm ở `content/test-status.tex`.
- `WiFi_Location_Optimizer_report.pdf` dùng tên dự án làm tên tệp tạm. Đổi phần đứng trước `_report.pdf` thành đúng tên nhóm trên LMS.
- `poster-A0.pdf` là poster 841 × 1189 mm. Mã nguồn có thể sửa tại `poster.py`.
- `evidence/` có kịch bản kiểm thử, bài thử và mẫu kết quả ẩn danh.

Biên dịch từ `report/` bằng `xelatex -interaction=nonstopmode -halt-on-error -jobname=WiFi_Location_Optimizer_report main.tex` hai lần. Dùng `python -m pip install reportlab` rồi `python poster.py --url <URL-landing-page>` để đổi QR và xuất lại poster.

## Chốt link và ký APK

1. Triển khai API theo [backend/README.md](../backend/README.md). Thiết lập biến repo `WLO_BACKEND_URL`, kiểm tra health, advice và việc thu số liệu của Prometheus.
2. Chạy **Assignment 3 checks** và lưu bằng chứng JUnit/lint. Cấu hình khóa ký qua bốn secrets mà workflow **Build signed APK** khai báo. Dùng khóa ký release của nhóm để giữ khả năng cập nhật cùng ứng dụng. Lấy đúng một APK từ artifact, cùng SHA-256 và commit SHA. Tạo GitHub Release cho đúng tag, ví dụ `v1.1.0`, đính kèm APK đã ký và checksum.
3. Trong GitHub Pages chọn GitHub Actions, chạy **Publish WLO landing page** trên `main`. Khi APK đã công bố, đổi nút tải và QR sang link phân phối thật. Xác nhận links ngoài phiên đăng nhập của thành viên nhóm.
4. Thử tải/cài từ link bằng Android 13. Ghi kết quả vào [ANDROID_13.md](evidence/ANDROID_13.md). Chụp màn hình Trang chủ, Đo và Đã lưu vào `evidence/screenshots/` dưới tên `home.png`, `measure.png` và `saved.png`. Sửa trang để ưu tiên ảnh bản APK và bỏ nhãn mô phỏng tương ứng. Ảnh công khai phải che SSID/BSSID, địa chỉ và các thông tin riêng.
5. Thử với ít nhất năm người ngoài nhóm sử dụng APK. Dùng [USER_TEST.md](evidence/USER_TEST.md) và [survey.csv](evidence/survey.csv). Kết xuất số liệu thật kèm mốc UTC, đối chiếu với tác vụ, ghi vấn đề trong GitHub Issues và ghi bằng chứng của một thay đổi đã kiểm lại.
6. Điền URL Organization/Project, landing page, poster, APK trực tiếp, QA, khảo sát và giám sát vào `content/06-evidence.tex`. Xác nhận vai trò và commit thực tế, sửa bản nháp bằng công việc của nhóm, cập nhật [AI_ASSISTANCE.md](../AI_ASSISTANCE.md). Bản chụp LMS báo tài khoản thuộc nhiều nhóm. Liên hệ giảng viên nếu tình trạng này vẫn ngăn nộp.

Tài liệu phát hành tham khảo [GitHub Releases](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository) và [GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site).
