# Sửa lỗi và tối ưu hóa hệ thống (Bug Fixes & Refactoring)

Mục tiêu là khắc phục các lỗi biên dịch, xung đột tên gọi và hoàn thiện cơ chế phân quyền Camera để ứng dụng chạy ổn định nhất.

## User Review Required

> [!IMPORTANT]
> - **Xung đột tên gọi:** Tôi sẽ đổi tên Composable `UserCard` trong màn hình gợi ý thành `UserEntityItem` để tránh nhầm lẫn với lớp dữ liệu `UserCard` dùng cho thuật toán.
> - **Quyền Camera:** Đảm bảo CameraX hoạt động đúng với các yêu cầu bảo mật của Android (Opt-in cho Experimental APIs).

## Proposed Changes

### 1. ViewModel Logic (`CardViewModel.kt`)
- Khắc phục lỗi truyền thiếu tham số `id` khi khởi tạo `UserCard`.

### 2. Màn hình Gợi ý (`RecommendationScreen.kt`)
- Đổi tên `UserCard` thành `UserEntityItem` để giải quyết xung đột với data class.

### 3. Màn hình Quét QR (`ScannerCompose.kt`)
- Bổ sung `@androidx.camera.core.ExperimentalGetImage` vào đúng vị trí để truy cập hình ảnh từ Media.
- Sửa lỗi thụt lề (Indentation) gây ra cảnh báo/lỗi biên dịch.

### 4. Dọn dẹp mã nguồn
- Loại bỏ các `import` dư thừa và các biến không sử dụng (như `isDark` trong `CardScreen`).

## Verification Plan

### Automated Verification
- Kiểm tra tính hợp lệ của mã nguồn thông qua công cụ phân tích tĩnh.

### Manual Verification
- Mở màn hình Thẻ và Danh bạ xem có bị văng app không.
- Kiểm tra tính năng quét QR xem có hiển thị hình ảnh camera không.
