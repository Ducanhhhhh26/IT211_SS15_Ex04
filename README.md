# Ex04 - Database-backed Spring Security Demo

## Phân tích yêu cầu

### 1) UserDetailsService
- `CustomUserDetailsService` là lớp Spring Security dùng để lấy thông tin người dùng từ database theo `username`.
- Nó trả về `UserDetails` gồm `username`, `password` đã hash, và danh sách vai trò.
- Nhờ đó hệ thống không còn phụ thuộc tài khoản hard-code trong bộ nhớ.

### 2) PasswordEncoder
- `PasswordEncoder` dùng để mã hóa mật khẩu khi lưu và đối chiếu mật khẩu khi đăng nhập.
- Project này dùng `BCryptPasswordEncoder` vì có salt, khó brute-force, và hỗ trợ tốt cho web app hiện đại.

### 3) Vì sao không nên dùng plain text hoặc `NoOpPasswordEncoder`
- Nếu DB bị lộ, mật khẩu sẽ bị đọc trực tiếp.
- Mật khẩu plain text dễ bị tái sử dụng ở nhiều hệ thống khác, gây chiếm đoạt tài khoản dây chuyền.
- `NoOpPasswordEncoder` không cung cấp bảo vệ thực sự, chỉ là so khớp chuỗi thô.

### 4) Vì sao chọn BCrypt
- BCrypt tạo hash khác nhau nhờ salt.
- Có thể tăng work factor theo thời gian.
- Phù hợp để bảo vệ mật khẩu trong ứng dụng web.

## Mục tiêu
- Đọc người dùng và vai trò trực tiếp từ database.
- Dùng `BCryptPasswordEncoder` để mã hóa mật khẩu.
- Hỗ trợ nhiều vai trò cho mỗi người dùng.
- Minh họa luồng xác thực qua `CustomUserDetailsService`.

## Chạy ứng dụng
```powershell
.\gradlew.bat bootRun
```

## Kiểm thử
```powershell
.\gradlew.bat test
```

## Tài khoản mẫu
- `admin` / `Admin@123`
- `librarian` / `Librarian@123`
- `student` / `Student@123`

## Ghi chú
Ứng dụng sử dụng H2 in-memory để có thể chạy ngay mà không cần cấu hình database ngoài. Có thể thay bằng MySQL bằng cách sửa `src/main/resources/application.properties`.
