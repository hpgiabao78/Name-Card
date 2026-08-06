# Kế hoạch Tái cấu trúc Package dự án Elix

Thực hiện tổ chức lại toàn bộ mã nguồn theo kiến trúc lớp (Layered Architecture) và tính năng (Feature-based) để tăng khả năng bảo trì và mở rộng.

## Các thay đổi đề xuất

### 1. Khởi tạo cấu trúc thư mục mới
Tạo các thư mục tương ứng với các package mới:
- `data/model`, `data/remote`, `data/repository`
- `domain/recommendation`
- `ui/theme`, `ui/navigation`, `ui/components`, `ui/viewmodel`, `ui/screens/...`

### 2. Lớp Dữ liệu (Data Layer)

#### [NEW] [UserCard.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/data/model/UserCard.kt)
- Di chuyển `UserCard` từ `RecommendationLogic.kt`.
- Package: `com.example.myapplication1.data.model`.

#### [NEW] [DataModels.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/data/model/DataModels.kt)
- Di chuyển `ScanHistoryItem`, `CardActivityStats`, `UserData` từ file gốc.
- Package: `com.example.myapplication1.data.model`.

#### [NEW] [SupabaseClient.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/data/remote/SupabaseClient.kt)
- Di chuyển từ `utils/SupabaseClient.kt`.
- Package: `com.example.myapplication1.data.remote`.

#### [NEW] [RemoteRepository.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/data/remote/RemoteRepository.kt)
- Di chuyển từ `data/RemoteRepository.kt`.
- Package: `com.example.myapplication1.data.remote`.

#### [MODIFY] [AuthRepository.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/data/repository/AuthRepository.kt)
- Cập nhật import `SupabaseClient` từ package mới.

### 3. Lớp Nghiệp vụ (Domain Layer)

#### [MODIFY] `CategoryClassifier.kt`, `JobVectorizer.kt`
- Di chuyển vào `domain/recommendation/`.
- Package: `com.example.myapplication1.domain.recommendation`.

#### [NEW] [RecommendationEngine.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/domain/recommendation/RecommendationEngine.kt)
- Chứa `DataLoader` và `SmartSuggestionEngine` (phần còn lại của `RecommendationLogic.kt`).
- Package: `com.example.myapplication1.domain.recommendation`.

### 4. Lớp Giao diện (UI Layer)

#### [MODIFY] `EmeraldTheme.kt`
- Di chuyển vào `ui/theme/`.
- Package: `com.example.myapplication1.ui.theme`.

#### [MODIFY] `CardViewModel.kt`, `AuthViewModel.kt`
- Di chuyển/đảm bảo nằm trong `ui/viewmodel/`.
- Package: `com.example.myapplication1.ui.viewmodel`.

#### [NEW] [AnimatedComponents.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/components/AnimatedComponents.kt)
- Chứa `AnimatedCounterText` và `LiveDot` (tách từ `Utils.kt`).
- Package: `com.example.myapplication1.ui.components`.

#### [NEW] [MainScreen.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/navigation/MainScreen.kt)
- Chứa `sealed class MainScreen` (tách từ `MainActivity.kt`).
- Package: `com.example.myapplication1.ui.navigation`.

#### [NEW] [AppNavigation.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/ui/navigation/AppNavigation.kt)
- Chứa `MainAppScreen` (tách từ `MainActivity.kt`).
- Package: `com.example.myapplication1.ui.navigation`.

#### [NEW] Thư mục `ui/screens/`
Tổ chức lại các màn hình:
- `auth/`: `AuthScreenScaffold.kt`, `LoginScreen.kt`, `RegisterScreen.kt`.
- `card/`: `CardScreen.kt` (từ `CardCompose.kt`).
- `scanner/`: `ScannerScreen.kt` (từ `ScannerCompose.kt`).
- `contacts/`: `ContactsScreen.kt` (từ `ContactsCompose.kt`).
- `analytics/`: `AnalyticsScreen.kt` (tách từ `MainActivity.kt`).
- `settings/`: `SettingsScreen.kt` (tách từ `MainActivity.kt`).

> [!NOTE]
> Các Composable phụ chỉ dùng nội bộ sẽ được đánh dấu `private`.

### 5. Lớp Tiện ích (Utils Layer)

#### [NEW] [VCardHelper.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/utils/VCardHelper.kt), [QRCodeHelper.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/utils/QRCodeHelper.kt)
- Tách từ `Utils.kt`.
- Package: `com.example.myapplication1.utils`.

### 6. Cập nhật MainActivity

#### [MODIFY] [MainActivity.kt](file:///D:/rtyuio/app/src/main/java/com/example/myapplication1/MainActivity.kt)
- Rút gọn, chỉ còn khởi tạo Activity và gọi `MainAppScreen`.

## Kế hoạch Xác minh

### Kiểm tra build
- Chạy lệnh biên dịch để đảm bảo không còn lỗi `Unresolved reference`.

### Kiểm tra Logic
- Đảm bảo ứng dụng vẫn khởi chạy đúng màn hình Login/Card tùy theo trạng thái đăng nhập.
- Kiểm tra các chức năng: Quét mã, Gợi ý liên hệ, Thêm vào danh bạ, Thống kê, Cài đặt.

> [!CAUTION]
> Quá trình di chuyển file và đổi package sẽ gây lỗi tạm thời trong IDE cho đến khi tất cả các file được cập nhật import. Tôi sẽ thực hiện theo trình tự từ lớp dữ liệu lên lớp giao diện.
