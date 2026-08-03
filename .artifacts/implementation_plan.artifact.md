# Cập nhật Chi tiết Liên hệ và Logic Gợi ý

Cải tiến màn hình Chi tiết Liên hệ để hỗ trợ chức năng "Thêm vào danh bạ" khi mở từ phần Gợi ý, đồng thời tối ưu hóa logic để tự động ẩn liên hệ sau khi đã lưu.

## Các thay đổi đề xuất

### 1. Giao diện người dùng (UI Layer)

#### [MODIFY] [ContactsCompose.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ContactsCompose.kt)
- **`ContactsScreen`**:
    - Thêm state `isSuggestionSelected: Boolean` để theo dõi nguồn gốc của liên hệ đang được xem.
    - Cập nhật sự kiện click tại `SuggestedMiniItem` để đặt `isSuggestionSelected = true`.
    - Cập nhật sự kiện click tại `ContactRow` để đặt `isSuggestionSelected = false`.
- **`ContactDetailDialog`**:
    - Thêm tham số `isFromSuggestion: Boolean` và `onAddToContacts: (UserCard) -> Unit`.
    - **Logic hiển thị nút**:
        - Nếu `isFromSuggestion == true`: Ẩn nút "Delete Contact", hiện nút "Thêm vào danh bạ" (viền EmeraldSecondary, nền trắng, pill shape).
        - Nếu `isFromSuggestion == false`: Giữ nguyên nút "Delete Contact".
    - Hiển thị `Toast` thông báo "Đã thêm vào danh bạ" khi thực hiện lưu thành công.

### 2. Lớp Logic (ViewModel Layer)

#### [MODIFY] [CardViewModel.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/CardViewModel.kt)
- Cập nhật hàm `addContact`:
    - Sau khi thêm vào danh sách `_savedContacts`, thực hiện lọc bỏ liên hệ này khỏi `_syncRecommendedUsers` để cập nhật UI ngay lập tức.
- Cập nhật `calculateRecommendations`:
    - Thực hiện lọc danh sách người dùng đầu vào, loại bỏ những người đã có trong danh bạ (`_savedContacts`) trước khi tính toán gợi ý. Điều này đảm bảo khi danh sách gợi ý được tính lại (ví dụ sau khi `refreshData`), các liên hệ đã lưu sẽ không xuất hiện lại.

## Kế hoạch Xác minh

### Kiểm tra thủ công
- **Từ mục Gợi ý**:
    1. Nhấn vào một liên hệ trong "Gợi ý cho bạn".
    2. Xác nhận không thấy nút "Delete Contact".
    3. Nhấn "Thêm vào danh bạ".
    4. Kiểm tra: Dialog đóng lại, Toast hiện lên, liên hệ xuất hiện trong "Tất cả liên hệ" và biến mất khỏi dải "Gợi ý cho bạn".
- **Từ mục Tất cả liên hệ**:
    1. Nhấn vào một liên hệ đã lưu.
    2. Xác nhận thấy nút "Delete Contact" và không thấy nút "Thêm vào danh bạ".
    3. Thử xóa liên hệ và kiểm tra danh sách được cập nhật.
