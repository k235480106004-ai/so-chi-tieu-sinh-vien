# Sổ Chi Tiêu Sinh Viên
## Tác giả
- Họ tên: Vu The Anh
  
- MSSV: K235480106004

-Lớp: K59.KTP.K01

Ứng dụng Android giúp sinh viên quản lý thu chi hằng ngày, theo dõi ngân sách tháng và trực quan hóa thói quen chi tiêu bằng biểu đồ — hoạt động **hoàn toàn offline**, không cần kết nối mạng hay API key.

## Chức năng chính

- **Quản lý giao dịch thu/chi**: Thêm, sửa, xóa khoản thu và chi (số tiền VNĐ, danh mục có biểu tượng trực quan, ngày `dd/MM/yyyy`, ghi chú). Dùng chung màn hình khi thêm mới và chỉnh sửa.
- **Tài khoản cục bộ & Bảo mật**:
  - Đăng ký, đăng nhập, đăng xuất và ghi nhớ phiên làm việc bằng DataStore.
  - Mật khẩu được băm bằng thuật toán **PBKDF2WithHmacSHA256** kèm salt ngẫu nhiên 16 byte và so sánh hằng thời gian.
  - Dữ liệu giao dịch và ngân sách được tách biệt chặt chẽ theo từng tài khoản trong Room Database.
- **5 màn hình chính trên thanh điều hướng dưới**:
  1. **Trang chủ**: Số dư tháng, tổng thu, tổng chi, thẻ tiến độ ngân sách còn lại, nút thao tác nhanh và 5 giao dịch gần đây.
  2. **Giao dịch**: Danh sách nhóm theo từng ngày (`dd/MM/yyyy`), lọc theo tháng, lọc Tất cả / Chi tiêu / Thu nhập, tìm kiếm theo ghi chú/danh mục/số tiền, sửa và xóa có hộp thoại xác nhận.
  3. **Thống kê**: Biểu đồ thanh tổng quan Thu - Chi, biểu đồ tròn (Donut) phân bổ chi tiêu/thu nhập theo danh mục kèm tỷ lệ %, và biểu đồ cột so sánh 6 tháng gần đây.
  4. **Ngân sách**: Đặt hoặc cập nhật hạn mức chi theo tháng (kèm gợi ý nhanh), thanh tiến độ đổi màu theo ngưỡng, banner cảnh báo khi đạt **80%** và khi **vượt 100%**.
  5. **Cá nhân**: Thông tin tài khoản, đổi tên hiển thị, đổi mật khẩu, bật/tắt giao diện Sáng/Tối, cấu hình thông báo cảnh báo ngân sách (hỗ trợ xin quyền `POST_NOTIFICATIONS` trên Android 13+) và đăng xuất.
- **Kiểm tra dữ liệu đầy đủ**: Số tiền lớn hơn `0`, bắt buộc chọn danh mục và ngày, email đúng định dạng và không trùng lặp, mật khẩu từ `6` ký tự và khớp khi nhập lại.
- **Trạng thái trống thân thiện**: Hiển thị minh họa và gợi ý thao tác khi chưa có dữ liệu.

## Công nghệ sử dụng

- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose, Material 3 (hỗ trợ Sáng / Tối, bảng màu xanh lá nhạt & trắng, font `Be Vietnam Pro` đóng gói nội bộ)
- **Kiến trúc**: MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, Repository Pattern, `AppContainer`)
- **Lưu trữ cục bộ**: Room Database (với KSP) + Jetpack DataStore Preferences
- **Điều hướng**: Navigation Compose (tự thích ứng `NavigationBar` trên điện thoại và `NavigationRail` trên màn hình rộng)
- **Đồ họa & Ảnh**: Compose Canvas Charts, Coil
- **Bảo mật**: `PBKDF2WithHmacSHA256` (`javax.crypto.SecretKeyFactory`) + `SecureRandom` salt

## Cấu trúc thư mục

```text
app/src/main/java/com/example/
├── MainActivity.kt                 # Điểm khởi chạy ứng dụng, edge-to-edge & theme
├── StudentExpenseApp.kt            # Application khởi tạo AppContainer
├── di/
│   └── AppContainer.kt             # Khởi tạo phụ thuộc thủ công (DB, DataStore, Repo)
├── security/
│   └── PasswordHasher.kt           # Băm & xác thực mật khẩu PBKDF2 kèm salt
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt          # Cấu hình Room Database
│   │   ├── SessionPreferences.kt   # DataStore lưu phiên, sáng/tối, thông báo
│   │   ├── entity/                 # UserEntity, TransactionEntity, BudgetEntity
│   │   └── dao/                    # UserDao, TransactionDao, BudgetDao
│   ├── model/                      # MonthlySummary, CategoryBreakdown, BudgetAlertState...
│   └── repository/                 # AuthRepository, ExpenseRepository
├── util/
│   ├── BudgetNotifier.kt           # Notification channel & cảnh báo 80%/100%
│   ├── Categories.kt               # Danh mục thu/chi sinh viên + icon + màu biểu đồ
│   ├── DateUtils.kt                # Xử lý ngày tháng UTC epochDay tương thích API 24+
│   ├── Formatters.kt               # Định dạng tiền VNĐ và ngày dd/MM/yyyy
│   └── Validation.kt               # Kiểm tra email, mật khẩu, tên, số tiền
└── ui/
    ├── MainAppScaffold.kt          # Điều hướng Auth & 5 tab chính + FAB "+"
    ├── navigation/Routes.kt        # Khai báo route và mục thanh điều hướng
    ├── viewmodel/                  # AppViewModel, MainFinanceViewModel
    ├── components/                 # Charts.kt (Donut, Bar, Comparison), CommonComponents.kt
    ├── screens/                    # Auth, Home, Transactions, Statistics, Budget, Profile, Form
    └── theme/                      # Color.kt, Type.kt, Theme.kt
```

## Ảnh chụp màn hình (`screenshots/`)

Thư mục `screenshots/` đã được tạo sẵn để lưu ảnh chụp màn hình thực tế khi chạy trên thiết bị/máy ảo Android (môi trường build cloud hiện không có máy ảo để xuất ảnh trực tiếp). Xem hướng dẫn đặt tên ảnh tại [`screenshots/README.md`](screenshots/README.md).

## Hướng dẫn build APK

Yêu cầu: JDK 17+ và Android SDK (hoặc mở trực tiếp bằng Android Studio).

```bash
# Build bản Debug APK
./gradlew :app:assembleDebug

# File APK đầu ra nằm tại:
# app/build/outputs/apk/debug/app-debug.apk

# Chạy bộ kiểm thử đơn vị (JVM + Robolectric)
./gradlew :app:testDebugUnitTest
```
