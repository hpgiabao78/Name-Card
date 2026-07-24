# Kế hoạch triển khai - Khôi phục và Ổn định hóa ứng dụng

Tôi sẽ thực hiện việc hoàn tác vị trí của phần "Gợi ý cho bạn" và đưa giao diện về trạng thái ổn định nhất để loại bỏ hoàn toàn lỗi crash.

## Người dùng cần xem xét

> [!IMPORTANT]
> - **Hoàn tác vị trí**: Tôi sẽ đưa phần "Gợi ý cho bạn" xuống dưới cùng của trang Danh bạ như ban đầu.
> - **Đơn giản hóa dữ liệu**: Tôi sẽ tạm thời loại bỏ các khóa (key) phức tạp trong danh sách để tránh lỗi "Key Collision" (trùng lặp khóa) - nguyên nhân hàng đầu gây crash.
> - **Khôi phục màu sắc**: Trả lại màu Xanh Đen đặc trưng cho các thẻ Card để đảm bảo sự nhất quán.

## Các thay đổi đề xuất

### [Giao diện chính]

#### [SỬA] [MainActivity.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/MainActivity.kt)
- Di chuyển khối mã hiển thị "Gợi ý cho bạn" (LazyRow) xuống cuối `LazyColumn`.
- Sử dụng `itemsIndexed` thay vì `items` với key tự định nghĩa để đảm bảo tính duy nhất tuyệt đối theo chỉ số mảng.
- Loại bỏ các thay đổi màu sắc rực rỡ và quay về hệ màu Indigo/Navy ổn định hơn.

### [Logic Gợi ý]

#### [SỬA] [RecommendationLogic.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/RecommendationLogic.kt)
- Giữ nguyên phần sửa lỗi đọc JSON an toàn (`optString`) nhưng đảm bảo không có bất kỳ logic nào gây nặng máy khi tải trang.

## Kế hoạch xác minh

### Kiểm tra biên dịch
- Chạy lệnh Build full.

### Xác minh thủ công
- Kiểm tra trang Danh bạ xem đã hết crash chưa. Nếu vẫn crash, tôi sẽ tạm thời ẩn phần gợi ý AI để xác định chính xác nguyên nhân.

---
**Tôi sẽ tiến hành thực hiện ngay. Nếu có bất kỳ lỗi nào phát sinh, tôi sẽ lập tức loại bỏ phần mã đó như bạn đã yêu cầu.**
