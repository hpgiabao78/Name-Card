# Khắc phục tính năng Quét QR bằng Camera

Mục tiêu là sửa lỗi không truy cập được camera để quét QR bằng cách bổ sung cơ chế yêu cầu quyền (Runtime Permission) và hoàn thiện logic xử lý dữ liệu sau khi quét.

## User Review Required

> [!IMPORTANT]
> Ứng dụng cần quyền truy cập Camera để hoạt động. Tôi sẽ thêm một thông báo yêu cầu quyền ngay khi bạn mở màn hình Quét. Nếu bạn từ chối, ứng dụng sẽ không thể khởi động camera.

## Proposed Changes

### UI Components

#### [MODIFY] [ScannerCompose.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ScannerCompose.kt)
- **`ScanScreen`**:
    - Thêm `rememberLauncherForActivityResult` để yêu cầu quyền `Manifest.permission.CAMERA`.
    - Thêm trạng thái `hasCameraPermission` để theo dõi quyền.
    - Hiển thị nút "Cấp quyền Camera" hoặc tự động yêu cầu quyền khi vào màn hình.
    - Bổ sung logic xử lý trong `onCodeScanned`: Nếu quét được mã QR hợp lệ (định dạng liên hệ của ứng dụng), sẽ tự động lưu vào danh bạ và hiện Toast thông báo.
- **`SmartScannerView`**:
    - Chỉ khởi tạo `cameraProvider` khi quyền camera đã được cấp.

#### [MODIFY] [CardCompose.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/CardCompose.kt)
- Thêm kiểm tra quyền Camera tương tự trước khi mở hộp thoại quét QR/Thẻ.

## Verification Plan

### Manual Verification
- Mở tab **Quét**.
- Kiểm tra xem ứng dụng có hiện hộp thoại yêu cầu quyền Camera của hệ thống không.
- Sau khi cấp quyền, kiểm tra xem camera preview có hiển thị không.
- Thử quét một mã QR (có thể dùng chính mã QR từ tab "Thẻ" của máy khác hoặc ảnh mã QR) và xác nhận liên hệ được thêm vào danh bạ thành công.
