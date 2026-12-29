# NHẬT KÝ XÂY DỰNG ỨNG DỤNG SỔ CHI TIÊU SINH VIÊN
**Ý tưởng:** Sổ chi tiêu sinh viên

**Họ và tên:** Vũ Thế Anh

**Mã sinh viên:** K235480106004

**Lớp:** K59.KTP.K01

## 1. Ý tưởng ban đầu

Xây dựng ứng dụng Android có tên **Sổ chi tiêu sinh viên**, hỗ trợ sinh viên quản lý thu nhập, theo dõi chi tiêu và kiểm soát ngân sách cá nhân.

Các chức năng dự kiến:
- Theo dõi tổng số dư, thu nhập và chi tiêu.
- Thêm, sửa, xóa giao dịch.
- Phân loại các khoản chi tiêu.
- Thiết lập và theo dõi ngân sách.
- Thống kê thu nhập và chi tiêu.
- Quản lý thông tin cá nhân và cài đặt.

## 2. Xây dựng prompt

Sử dụng Claude để xây dựng và hoàn thiện prompt mô tả ý tưởng, giao diện và các chức năng của ứng dụng.

Đưa ý tưởng và các yêu cầu vào một công cụ AI (ChatGPT, Claude, Gemini…).
Mô tả rõ yêu cầu về giao diện, luật chơi hoặc chức năng, và các yêu cầu khác.
Trao đổi qua lại để tinh chỉnh, cho đến khi có một prompt hoàn chỉnh dùng cho Google AI Studio.

![Xác định ý tưởng và yêu cầu ứng dụng](images/01-y-tuong-prompt.png)
![Xác định quy trình triển khai dự án](images/02-y-tuong-prompt.png)
![Xây dựng danh sách chức năng ứng dụng](images/03-y-tuong-prompt.png)
![Hoàn thiện prompt kỹ thuật](images/04-y-tuong-prompt.png)
![Hoàn thiện yêu cầu dữ liệu và giao diện](images/05-y-tuong-prompt.png)
## 3. Sinh mã nguồn bằng Google AI Studio

Sử dụng Google AI Studio để tạo mã nguồn ứng dụng Android dựa trên prompt đã hoàn thiện.

Công nghệ sử dụng:
- Kotlin.
- Jetpack Compose.
- Material 3.
- Room Database.
- Kiến trúc MVVM.

Sau khi sinh mã nguồn, tiến hành kiểm tra và hoàn thiện các thành phần của dự án.

![Tạo ứng dụng và xem trước giao diện](images/01-aistudio-sinh-code.png)
![Sinh mã nguồn và README.md](images/02-aistudio-sinh-code.png)
## 4. Đưa mã nguồn lên GitHub

Tạo repository Public với tên `so-chi-tieu-sinh-vien`.

Tiến hành tải mã nguồn dự án lên GitHub thông qua giao diện web. Kiểm tra cấu trúc thư mục và các tệp cấu hình sau khi tải lên.

![Đưa mã nguồn lên GitHub](images/01-push-github.png)

Repository: https://github.com/k235480106004-ai/so-chi-tieu-sinh-vien

## 5. Mở và biên dịch bằng Android Studio

Sử dụng Android Studio để mở dự án từ repository GitHub.

Tiến hành đồng bộ Gradle, kiểm tra cấu hình và biên dịch ứng dụng.

### Bước 1. Clone mã nguồn từ GitHub

Sử dụng Android Studio để clone mã nguồn dự án từ repository GitHub về máy tính.

![Clone mã nguồn từ GitHub](images/01-clone-du-an-tu-github.png)

### Bước 2. Mở dự án và đọc README

Sau khi clone thành công, mở dự án bằng Android Studio. Kiểm tra cấu trúc thư mục và đọc tệp README.md để tìm hiểu thông tin về dự án.

![Mở dự án và đọc README](images/02-mo-du-an-va-doc-readme.png)

### Bước 3. Đồng bộ Gradle

Tiến hành đồng bộ Gradle để tải các thư viện cần thiết và cấu hình môi trường cho dự án Android.

![Đồng bộ Gradle](images/03-dong-bo-gradle-va-build-lan-dau.png)

### Bước 4. Cấu hình Gradle và biên dịch APK

Kiểm tra cấu hình Gradle, thực hiện biên dịch ứng dụng và tạo file APK bằng Android Studio.

![Cấu hình Gradle và biên dịch APK](images/04-cau-hinh-gradle-va-build-apk.png)

### Bước 5. Kiểm tra cấu trúc dự án Android Studio

Kiểm tra lại cấu trúc mã nguồn và các thành phần của dự án sau khi hoàn tất quá trình biên dịch.

![Kiểm tra cấu trúc dự án](images/05-kiem-tra-cau-truc-du-an-android-studio.png)

## 6. Chạy thử ứng dụng

Chạy ứng dụng trên Android Emulator hoặc thiết bị Android thật để kiểm tra giao diện và các chức năng.

Mở Android Studio, truy cập Running Devices và khởi động máy ảo Android để chuẩn bị chạy ứng dụng.

Chọn cấu hình ứng dụng SoChiTieuSinhVien, nhấn nút Run trên Android Studio để cài đặt và khởi chạy ứng dụng.


Kiểm tra giao diện đăng nhập và các trường nhập thông tin tài khoản.

![Màn hình đăng nhập](images/01-man-hinh-dang-nhap.png)


Tiến hành đăng ký tài khoản mới trên ứng dụng.

![Màn hình đăng ký tài khoản](images/03-man-hinh-dang-ky-tai-khoan.png)


Sử dụng tài khoản vừa đăng ký để đăng nhập và kiểm tra giao diện trang chủ.

![Màn hình chính sau đăng nhập](images/02-man-hinh-chinh-sau-dang-nhap.png)


Truy cập mục Giao dịch, chọn Chi tiêu để kiểm tra danh sách các khoản chi.

![Danh sách giao dịch chi tiêu](images/04-danh-sach-giao-dich-chi-tieu.png)


Chọn tab Thu nhập để kiểm tra danh sách các khoản thu.

![Danh sách giao dịch thu nhập](images/05-danh-sach-giao-dich-thu-nhap.png)


Truy cập mục Thống kê để kiểm tra dữ liệu chi tiêu theo danh mục.

![Thống kê chi tiêu theo danh mục](images/06-thong-ke-chi-tieu-theo-danh-muc.png)


Quan sát biểu đồ thống kê thu nhập và chi tiêu theo thời gian.

![Biểu đồ thống kê theo thời gian](images/07-bieu-do-thong-ke-theo-thoi-gian.png)


Truy cập mục Ngân sách để kiểm tra thông tin ngân sách và số tiền đã chi.

![Màn hình ngân sách](images/08-man-hinh-ngan-sach.png)


Truy cập mục Cá nhân để kiểm tra thông tin tài khoản và giao diện cài đặt.

![Màn hình cá nhân và chế độ tối](images/09-man-hinh-ca-nhan-che-do-toi.png)

## 7. Kết luận

Ứng dụng Sổ chi tiêu sinh viên được xây dựng nhằm hỗ trợ sinh viên quản lý tài chính cá nhân một cách thuận tiện, trực quan và hiệu quả.

Toàn bộ mã nguồn, tài liệu giới thiệu, nhật ký thực hiện và ảnh minh chứng được lưu trữ trong repository GitHub của dự án.
