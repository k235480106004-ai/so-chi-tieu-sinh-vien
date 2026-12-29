# NHẬT KÝ XÂY DỰNG ỨNG DỤNG SỔ CHI TIÊU SINH VIÊN
Đề tài: Sổ chi tiêu sinh viên
Họ và tên: Vũ Thế Anh
Mã sinh viên: K235480106004
Lớp: K59.KTP.K01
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

Yêu cầu giao diện hiện đại, thân thiện với sinh viên, sử dụng màu xanh lá nhạt và trắng.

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

![Biên dịch ứng dụng bằng Android Studio](images/04-android-studio-build.png)

## 6. Chạy thử ứng dụng

Chạy ứng dụng trên Android Emulator hoặc thiết bị Android thật để kiểm tra giao diện và các chức năng.

![Ứng dụng chạy trên thiết bị Android](images/05-app-chay-tren-dien-thoai.png)

## 7. Kết luận

Ứng dụng Sổ chi tiêu sinh viên được xây dựng nhằm hỗ trợ sinh viên quản lý tài chính cá nhân một cách thuận tiện, trực quan và hiệu quả.

Toàn bộ mã nguồn, tài liệu giới thiệu, nhật ký thực hiện và ảnh minh chứng được lưu trữ trong repository GitHub của dự án.
