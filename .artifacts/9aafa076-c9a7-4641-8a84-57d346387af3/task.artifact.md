# Danh sách công việc - Đồng bộ số liệu & Animate Chấm Live

- [x] Cập nhật `DataModels.kt`: Thêm `CardActivityStats`
- [x] Cập nhật `utils/Utils.kt`: Thêm Composable `LiveDot` dùng chung
- [x] Cập nhật `CardViewModel.kt`: Khai báo `cardStats` StateFlow
- [x] Cập nhật `MainActivity.kt`:
    - [x] Đồng bộ hóa dữ liệu trong `AnalyticsScreen` từ `cardStats`
    - [x] Thêm chỉ số "Tương tác" vào trang Phân tích
- [x] Cập nhật `CardCompose.kt`:
    - [x] Sử dụng `LiveDot` cho tiêu đề và mục NFC
    - [x] Đồng bộ hóa 3 chỉ số chính từ `cardStats`
- [x] Chạy `gradle_build` xác nhận thành công
