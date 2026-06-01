Bối cảnh & Nghiệp vụ

Bạn là trưởng nhóm phát triển hệ thống quản lý thư viện số của 'EduLibrary Corp'. Hệ thống đã có cơ sở dữ liệu users với các trường username, password (lưu HASH) và roles. Tuy nhiên, cơ chế xác thực hiện tại vẫn dùng tài khoản cứng trong bộ nhớ, không tận dụng được dữ liệu từ database. Điều này đặt ra một thách thức lớn trong việc quản lý người dùng một cách linh hoạt và bảo mật.

Quy tắc nghiệp vụ

Để đảm bảo hệ thống hoạt động hiệu quả và an toàn, chúng ta cần tuân thủ các quy tắc nghiệp vụ sau:

Thông tin người dùng (bao gồm username, mật khẩu đã được mã hóa, và các vai trò tương ứng) phải được truy xuất trực tiếp từ database. Điều này giúp hệ thống phản ánh đúng trạng thái người dùng và dễ dàng quản lý.
Mật khẩu của người dùng phải được mã hóa bằng một thuật toán an toàn và hiện đại. Cụ thể, chúng ta sẽ sử dụng BCrypt để bảo vệ dữ liệu nhạy cảm này.
Hệ thống phải hỗ trợ khả năng gán nhiều vai trò (ví dụ: USER, LIBRARIAN, ADMIN) cho mỗi người dùng, cho phép phân quyền chi tiết và linh hoạt.

---

## Bài làm / Phân tích yêu cầu

### Phần 1 - Phân tích logic

#### 1) Vai trò của `UserDetailsService`

`UserDetailsService` là cầu nối giữa Spring Security và nguồn dữ liệu người dùng thực tế.

- Khi người dùng gửi thông tin đăng nhập, Spring Security sẽ gọi `loadUserByUsername(...)`.
- `CustomUserDetailsService` truy vấn database để lấy thông tin người dùng theo `username`.
- Dữ liệu trả về phải bao gồm:
  - `username`
  - `password` đã được mã hóa
  - danh sách vai trò/quyền (`roles` hoặc `authorities`)

Trong kiến trúc này, `UserDetailsService` giúp hệ thống:

- Không còn phụ thuộc tài khoản cứng trong bộ nhớ.
- Luôn đồng bộ với dữ liệu thực trong database.
- Hỗ trợ mở rộng như thêm/sửa/xóa người dùng động.

#### 2) Vai trò của `PasswordEncoder`

`PasswordEncoder` chịu trách nhiệm:

- mã hóa mật khẩu khi tạo mới hoặc cập nhật mật khẩu;
- so sánh mật khẩu người dùng nhập vào với mật khẩu đã lưu trong database;
- đảm bảo Spring Security không so sánh chuỗi plain text trực tiếp.

Trong bài này, `BCryptPasswordEncoder` được dùng làm chuẩn mã hóa.

#### 3) Vì sao plain text hoặc `NoOpPasswordEncoder` cực kỳ nguy hiểm

Lưu mật khẩu dạng plain text hoặc dùng `NoOpPasswordEncoder` gần như đồng nghĩa với việc không có bảo vệ mật khẩu.

Rủi ro chính:

- **Rò rỉ trực tiếp**: nếu DB bị lộ, toàn bộ mật khẩu có thể đọc ngay lập tức.
- **Tái sử dụng mật khẩu**: người dùng thường dùng lại mật khẩu ở nhiều hệ thống; một lần lộ có thể dẫn tới chiếm đoạt nhiều tài khoản.
- **Tấn công nội bộ**: quản trị viên, log, backup, môi trường staging có thể vô tình lộ thông tin.
- **Không có lớp phòng thủ bổ sung**: mã hóa ở tầng ứng dụng là lớp bảo vệ cuối cùng; chỉ dựa vào bảo mật mạng hay bảo vệ DB là chưa đủ.

Ngay cả khi database được bảo vệ tốt bằng firewall, VPN, phân quyền truy cập hoặc mã hóa ổ đĩa, dữ liệu vẫn có thể bị lộ qua:

- lỗi ứng dụng,
- cấu hình sai quyền,
- backup bị rò rỉ,
- tài khoản nội bộ bị xâm nhập,
- hoặc truy vấn trái phép từ môi trường phát triển.

#### 4) Vì sao `BCryptPasswordEncoder` được khuyến nghị

BCrypt là lựa chọn phổ biến cho ứng dụng web hiện đại vì:

- **Có salt tự động**: cùng một mật khẩu sẽ tạo ra giá trị hash khác nhau.
- **Tính toán chậm có chủ đích**: làm giảm hiệu quả của brute-force và rainbow table.
- **Có thể điều chỉnh work factor**: tăng độ khó theo thời gian khi phần cứng mạnh hơn.
- **Được hỗ trợ rộng rãi** trong Spring Security và dễ tích hợp.

Tóm lại, BCrypt giúp cân bằng giữa bảo mật và khả năng vận hành thực tế.

---

### Phần 2 - Sơ đồ kiến trúc luồng xác thực

```mermaid
graph TD
	A[Người dùng nhập username/password] --> B[Spring Security Filter Chain]
	B --> C[AuthenticationManager]
	C --> D[DaoAuthenticationProvider]
	D --> E[CustomUserDetailsService.loadUserByUsername]
	E --> F[(Database)]
	F --> G[AppUser + AppRole]
	E --> D
	D --> H[PasswordEncoder: BCryptPasswordEncoder]
	H --> I{So sánh mật khẩu}
	I -- Hợp lệ --> J[Authentication thành công]
	I -- Không hợp lệ --> K[Authentication thất bại]
	J --> L[Sinh SecurityContext / Session]
	L --> M[Người dùng truy cập tài nguyên theo role]
```

#### Giải thích các thành phần chính

- **Spring Security Filter Chain**: nhận request đăng nhập và điều phối quá trình xác thực.
- **AuthenticationManager**: điều phối provider xác thực phù hợp.
- **DaoAuthenticationProvider**: dùng `UserDetailsService` + `PasswordEncoder` để xác thực người dùng từ DB.
- **CustomUserDetailsService**: truy vấn DB và ánh xạ dữ liệu người dùng thành `UserDetails`.
- **PasswordEncoder**: so sánh mật khẩu nhập vào với hash đã lưu.
- **SecurityContext / Session**: lưu trạng thái đã đăng nhập để dùng cho các request tiếp theo.

#### Kiến trúc đề xuất trong project này

- `springboot.ex04.entity.AppUser`: lưu username, password hash.
- `springboot.ex04.entity.AppRole`: lưu vai trò.
- `springboot.ex04.repository.UserRepository`: truy vấn user theo username.
- `springboot.ex04.service.CustomUserDetailsService`: nạp user + roles.
- `springboot.ex04.config.SecurityConfig`: cấu hình `BCryptPasswordEncoder` và rule bảo mật.
- `springboot.ex04.config.DataInitializer`: tạo dữ liệu mẫu để demo và kiểm thử.

---

### Ghi chú triển khai

Project đã được cấu hình theo hướng:

- dùng database thay cho in-memory user;
- dùng BCrypt để mã hóa mật khẩu;
- hỗ trợ nhiều vai trò cho mỗi người dùng;
- có dữ liệu mẫu để kiểm thử nhanh.

Vấn đề hiện tại

Mặc dù hệ thống đã có database chứa thông tin người dùng với mật khẩu được mã hóa, Spring Security hiện tại vẫn đang sử dụng cấu hình người dùng cứng (in-memory) hoặc các phương pháp mã hóa mật khẩu không an toàn (ví dụ: NoOpPasswordEncoder). Điều này tạo ra một số vấn đề nghiêm trọng:

Thiếu linh hoạt: Việc quản lý người dùng trở nên cồng kềnh, không thể thêm, sửa, xóa người dùng một cách động mà phải khởi động lại ứng dụng.
Lỗ hổng bảo mật nghiêm trọng: Mật khẩu được lưu trữ/xử lý không an toàn có thể dẫn đến các cuộc tấn công chiếm đoạt tài khoản, làm mất dữ liệu người dùng và uy tín của hệ thống.
Yêu cầu nộp bài

Phần 1 - Phân tích logic:
Phân tích vai trò và chức năng của UserDetailsService và PasswordEncoder trong kiến trúc bảo mật của Spring Security.
Giải thích chi tiết tại sao việc lưu trữ mật khẩu 'plain text' (dạng văn bản thuần túy) hoặc sử dụng NoOpPasswordEncoder là cực kỳ nguy hiểm, ngay cả khi database được bảo vệ bằng các biện pháp an ninh mạng mạnh mẽ.
Đồng thời, giải thích tại sao BCryptPasswordEncoder được khuyến nghị sử dụng rộng rãi trong các ứng dụng web hiện đại để mã hóa mật khẩu.
Phần 2 - Thực thi:
Đề xuất và phác thảo một kiến trúc giải pháp bằng cách vẽ sơ đồ luồng (có thể là sơ đồ UML hoặc sơ đồ dạng graph TD). Sơ đồ này cần mô tả rõ ràng cách Spring Security tương tác với CustomUserDetailsService và PasswordEncoder từ khi một yêu cầu đăng nhập được gửi đến.
Trong sơ đồ, hãy làm rõ các thành phần chính tham gia vào quá trình xác thực và luồng dữ liệu giữa chúng.