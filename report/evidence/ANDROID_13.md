# Ma trận nghiệm thu APK trên Android 13

Điền thiết bị, API level, tag/commit, SHA-256, ngày chạy, người chạy và link APK trước mỗi phiên. Dùng `Chưa chạy`, `Đạt` hoặc `Lỗi`, ghi thực tế và đính kèm ảnh/log đã ẩn thông tin cá nhân.

| ID | Điều kiện và thao tác | Kỳ vọng | Thực tế |
| --- | --- | --- | --- |
| A01 | Tải qua link ngoài phiên đăng nhập dự án và cài APK | Android API 33 cài và mở được; phiên bản đúng | Chưa chạy |
| A02 | Tắt dịch vụ vị trí | Hướng dẫn bật vị trí, nút đo bị chặn, app hoạt động | Chưa chạy |
| A03 | Từ chối quyền, sau đó thử chỉ cấp quyền gần đúng | Hiển thị cách cấp quyền chính xác nếu cần; không đo bằng dữ liệu sai | Chưa chạy |
| A04 | Tắt Wi-Fi, giữ 4G | Báo cần Wi-Fi và khóa nút đo | Chưa chạy |
| A05 | Tắt Wi-Fi hoặc chuyển SSID trong khi đo | Báo mạng đổi/lỗi/hết hạn an toàn; không giữ kết quả thành công giả | Chưa chạy |
| A06 | Đo rồi Back hoặc Home; quay lại và đo tiếp | Phiên cũ bị hủy, phiên mới hoạt động | Chưa chạy |
| A07 | Đi gần/xa router, giữ nguyên một SSID | RSSI phản ánh các mẫu được hệ điều hành cấp; ghi dBm theo thời gian, tránh giả định thay đổi mỗi giây | Chưa chạy |
| A08 | Đo hai chỗ cùng nhu cầu, đổi nhu cầu và xem lại | Nhóm cùng nhu cầu được so; thời điểm và SSID của kết quả cũ giữ đúng | Chưa chạy |
| A09 | Ngắt kết nối tới API gợi ý | Điểm và hướng dẫn cục bộ vẫn xem được; khôi phục khi API hoạt động | Chưa chạy |
| A10 | Bật rồi tắt thống kê; thực hiện một phép đo mỗi chế độ | Prometheus/summary nhận sự kiện khi bật; lượt kiểm tra khi tắt không tăng bộ đếm ứng dụng | Chưa chạy |
