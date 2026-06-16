# PS46876_TranHuuHao_Assignment

> Web app chia sẻ video (bài tập môn Java - FPT Polytechnic)

## Mô tả ngắn

Ứng dụng web cho phép người dùng duyệt, thích, chia sẻ video và quản trị nội dung qua giao diện admin.

## Công nghệ
- Frontend: JSP, JSTL, HTML, CSS, JavaScript, Bootstrap 5, Font Awesome
- Backend: Java 24, Jakarta Servlet, JPA (Hibernate), DAO pattern, Jakarta Mail
- Database: Microsoft SQL Server (persistence unit `ASM_Java4`)
- Build & test: Maven, JUnit 5, Mockito, Selenium

## Tính năng nổi bật (tóm tắt)
- Đăng ký / đăng nhập / phân quyền (User, Admin) và remember-me; bảo vệ các route quan trọng.
- Quản lý video (CRUD): thêm/sửa, bật/tắt hiển thị, validate YouTube ID, tự động tạo thumbnail.
- Duyệt video: tìm kiếm, phân trang (page size = 6), tăng lượt xem khi xem chi tiết.
- Favorite (like/unlike) và trang My Favorites.
- Chia sẻ qua email tới nhiều địa chỉ, xử lý lỗi gửi và lưu lịch sử chia sẻ.
- Dashboard admin: thống kê lượt xem, lượt thích, danh sách người thích và lịch sử chia sẻ.

## Cấu hình & chạy nhanh
1. Yêu cầu môi trường:
   - JDK 24
   - Maven
   - SQL Server (hoặc thay connection trong `src/main/resources/META-INF/persistence.xml`)
2. Cấu hình database:
   - Mở `src/main/resources/META-INF/persistence.xml` và cập nhật `jakarta.persistence.jdbc.url`, `user`, `password` theo môi trường của bạn.
   - Mặc định file cấu hình dùng DB `ASM_Java4` với `sa` / `123` (thay đổi để bảo mật).
3. Build:

```bash
mvn clean package
```

4. Triển khai:
   - Copy file WAR từ `target/` vào thư mục `webapps` của Tomcat hoặc deploy trên servlet container tương tự.
   - Truy cập `http://localhost:8080/{context}` (tùy cấu hình Tomcat).

5. Chạy test:

```bash
mvn test
```

6. Chạy Selenium E2E:

```bash
mvn test -Dselenium.enabled=true -Dselenium.baseUrl=http://localhost:8080/poly-1.0-SNAPSHOT
```

Luồng Selenium hiện kiểm tra: đăng ký sinh viên, đăng nhập sinh viên, đăng nhập admin, thêm/sửa/bật tắt video ở trang `admin/video`.

## Ghi chú quan trọng
- Thông tin gửi email đang được đặt cứng trong `src/main/java/com/hao/servlet/ShareServlet.java`. Thay bằng biến môi trường hoặc file cấu hình trước khi deploy thực tế.
- Project dùng Java 24 (cần JDK tương ứng để build).

## Liên hệ
- Tác giả: Trần Hữu Hào (PS46876)
