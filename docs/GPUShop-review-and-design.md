# GPUShop — Đánh giá ClothesShop và thiết kế hệ thống

> **Lưu ý:** viết khi dự án còn dùng SQL Server. Nay dùng PostgreSQL; schema hiện hành nằm ở `src/main/resources/db/migration`.

Bản nháp ngày 27/12/2026 · Nguồn: github.com/huyhoang-doit/ClothesShop, commit a9fcc24

**Phạm vi kiểm chứng:** đánh giá bằng cách đọc mã nguồn (phân tích tĩnh). Chưa biên dịch, chưa chạy ứng dụng, chưa kết nối SQL Server. “Lỗi xác nhận” nghĩa là lỗi thấy rõ từ luồng mã; “rủi ro” là điều cần kiểm thử thêm. Các phần giao diện (JSP) và một số servlet chỉ được rà theo điểm, không đọc toàn bộ.

## 1. Tóm tắt điều hành

ClothesShop là đồ án môn PRJ301 (Servlet/JSP/JDBC, MVC2, khoảng 8.500 dòng Java, không có test tự động). Cấu trúc thư mục rõ ràng, dễ học, nhưng **chưa đủ an toàn để làm nền cho một trang bán hàng thật**.

Bốn vấn đề nặng nhất:

- Người chưa đăng nhập có thể thực hiện thao tác quản trị.
- Có thể đổi mật khẩu người khác mà không cần mã xác nhận, và người dùng tự nâng mình lên Admin.
- Giỏ hàng dùng chung giữa mọi người dùng; đặt hàng có thể tính thiếu tiền hoặc ra số âm.
- Client secret, mật khẩu email và mật khẩu CSDL nằm công khai trong repo.

**Đề xuất:** giữ mô hình MVC2 và công nghệ Servlet/JSP/JDBC, nhưng dựng GPUShop thành mã mới có tầng Service, giao dịch CSDL và kiểm soát truy cập tập trung. Không sao chép nguyên ClothesShop rồi đổi tên.

## 2. Phân tích kiến trúc

| Thành phần | Vị trí | Vai trò thực tế |
| --- | --- | --- |
| Controller | src/java/clothingstore/controller | Servlet: web (login, shop, giỏ, hồ sơ, email) và admin. Chứa cả nghiệp vụ |
| DAO | dao/ | SQL bằng JDBC, mỗi phương thức tự mở một kết nối |
| Model | model/ | DTO, kèm Constants (bí mật) và Email (SMTP + mẫu HTML) |
| Utils | utils/ | DBContext, CartUtil, WishlistUtil |
| Filter | filter/ | AdminFilter, LoginFilter, HomeFilter (chặn truy cập .jsp trực tiếp) |
| View | web/view | JSP/JSTL, fragment AJAX, CSS/JS |
| CSDL | database/ | createtable.sql, data.sql chạy tay |
| Build và triển khai | build.xml, nbproject, Dockerfile | Ant/NetBeans, thư viện JAR chép tay trong library/ |

Phụ thuộc: Servlet tự tạo DAO bằng `new`, DAO kế thừa DBContext, DAO gọi DAO khác để ghép đối tượng. Không có tầng Service.

**Điểm mạnh về kiến trúc:** tách được controller, DAO, view; SQL không nằm trong JSP. **Điểm yếu:** nghiệp vụ đặt hàng nằm trong servlet, không có ranh giới giao dịch, cấu hình viết cứng trong mã.

Hai chỗ khác với CLAUDE.md: DataSource `DBCon` khai báo trong context.xml nhưng DBContext không dùng; thư mục `build/` (324 file) bị commit vào Git.

## 3. Điểm mạnh nên giữ

- Các DAO đã đọc dùng PreparedStatement với tham số; chưa thấy SQL Injection.
- Giá sản phẩm lấy từ CSDL phía server, trình duyệt không gửi giá.
- OrderItem lưu giá tại thời điểm mua.
- Người dùng và sản phẩm được xóa mềm (cột status).
- HomeFilter chặn truy cập JSP trực tiếp; phiên hết hạn sau 30 phút.
- Giấy phép MIT: được tái sử dụng nếu giữ thông báo bản quyền.

## 4. Điểm yếu tổng quát

- Ngoại lệ bị bắt rồi chỉ `printStackTrace` hoặc `log`, người dùng vẫn có thể thấy “thành công”.
- Không có connection pool; truy vấn N+1 ở danh sách sản phẩm và đơn hàng.
- Lọc, sắp xếp, phân trang thực hiện trong bộ nhớ sau khi tải toàn bộ sản phẩm.
- Mô hình dữ liệu gắn chặt với quần áo (size, colors, Types Áo/Quần), không dùng được cho GPU.
- Không có test, CI, migration hay ghi log có cấu trúc.

## 5. Lỗi chức năng

### BUG-01 · CRITICAL · Giỏ hàng dùng chung giữa mọi người dùng

- **Vị trí:** utils/CartUtil.java dòng 25; utils/WishlistUtil.java dòng 23.
- **Nguyên nhân:** `private static HashMap` là một đối tượng chung cho cả server, lại không an toàn luồng.
- **Tái hiện:** A thêm món vào giỏ; B (trình duyệt khác) thêm món; A thêm tiếp và nhận cả hàng của B.
- **Tác động:** lộ và trộn giỏ hàng, đặt sai đơn.
- **Cách sửa:** giỏ thuộc session hoặc bảng cart theo user; bỏ mọi trạng thái static có thể thay đổi.

### BUG-02 · CRITICAL · Hàng không tính tiền vẫn được đặt

- **Vị trí:** CheckoutServlet.java dòng 65–88.
- **Nguyên nhân:** chỉ cộng tiền khi tồn kho > 5 và số lượng < tồn kho, nhưng vòng tạo OrderItem và trừ kho chạy cho **mọi** món.
- **Tái hiện:** đặt 1 sản phẩm còn 3 chiếc: tổng đơn không gồm món này nhưng đơn vẫn có nó.
- **Tác động:** mất hàng, mất tiền.
- **Cách sửa:** một món không hợp lệ thì từ chối cả đơn; tổng tiền tính từ đúng danh sách được lưu.

### BUG-03 · CRITICAL · Chấp nhận số lượng âm hoặc bằng 0

- **Vị trí:** CartServlet.java dòng 57–58 và 83–84.
- **Tái hiện:** gọi thêm giỏ với quantity = -5 rồi đặt hàng.
- **Tác động:** tổng tiền âm, tồn kho tăng.
- **Cách sửa:** kiểm tra phía server và thêm `CHECK (quantity > 0)` trong CSDL.

### Các lỗi còn lại

| ID | Vị trí | Mức | Mô tả và tác động | Cách sửa |
| --- | --- | --- | --- | --- |
| BUG-04 | CheckoutServlet 77–88 | HIGH | Không có giao dịch: lỗi giữa chừng để lại đơn thiếu món, kho sai | Một transaction cho toàn bộ checkout |
| BUG-05 | OrderDAO 40; CheckoutServlet 80 | HIGH | Lấy đơn mới nhất toàn hệ thống (TOP 1): hai người đặt cùng lúc có thể gắn món vào đơn của nhau | Lấy khóa sinh ra từ chính câu INSERT |
| BUG-06 | ProductDAO.updateQuanityProduct 642–652 | HIGH | Ghi đè tồn kho bằng số cũ trong session: mất cập nhật, bán quá số lượng | UPDATE trừ kho có điều kiện |
| BUG-07 | CheckoutServlet 84; Email.sendEmail | MEDIUM | Gửi email đồng bộ trước khi lưu món; cổng SMTP bị gán bằng tên host | Gửi sau commit; cấu hình cổng 587 |
| BUG-08 | ProductDAO 38 | MEDIUM | “Hàng mới” viết cứng năm 2024 | Lọc theo khoảng ngày |
| BUG-09 | OrderDAO 29–35 | MEDIUM | Doanh thu tổng tính cả đơn chưa duyệt; doanh thu tháng không lọc năm | Thống nhất theo trạng thái và khoảng thời gian |
| BUG-10 | ProductDAO (unitSold) | MEDIUM | Không nơi nào cập nhật unitSold: “bán chạy” sai | Tính từ đơn đã hoàn tất |
| BUG-11 | RegisterServlet; UserDAO.registerUser | MEDIUM | Trùng username đã khóa: INSERT lỗi bị nuốt, vẫn báo thành công | Ràng buộc UNIQUE, xử lý lỗi rõ ràng |
| BUG-12 | Dockerfile | MEDIUM | COPY sqljdbc4.jar ở thư mục gốc trong khi file nằm ở library/: build image thất bại nếu không chép tay | Build nhiều giai đoạn bằng Maven |
| BUG-13 | ShopServlet (phân trang) | LOW | page = 0 hoặc không phải số gây ngoại lệ | Kiểm tra và giới hạn tham số |

## 6. Lỗ hổng bảo mật

### SEC-01 · CRITICAL · Filter chuyển hướng nhưng vẫn chạy tiếp

- **Vị trí:** AdminFilter.doFilter dòng 112–123; LoginFilter.doFilter dòng 112–118.
- **Nguyên nhân:** sau `sendRedirect` không có `return`, nên `chain.doFilter` vẫn chạy servlet phía sau.
- **Tái hiện (chỉ trên máy cục bộ):** gửi yêu cầu không có phiên tới một URL quản trị; trình duyệt bị chuyển hướng nhưng thao tác vẫn được thực hiện.
- **Cách sửa:** `return` ngay sau mỗi lần chuyển hướng; test tích hợp cho từng endpoint.

### SEC-02 · CRITICAL · Sửa và xóa người dùng không qua filter

- **Vị trí:** web.xml (filter-mapping của AdminFilter) thiếu `/DeleteUserServlet` và `/EditUserServlet`.
- **Tác động:** ai cũng có thể xem thông tin, khóa tài khoản hoặc cấp quyền Admin.
- **Cách sửa:** gom URL quản trị dưới `/admin/*` và chặn mặc định.

### SEC-03 · CRITICAL · Đặt lại mật khẩu không cần mã

- **Vị trí:** ForgotPasswordServlet.java dòng 83–87.
- **Nguyên nhân:** email được lưu vào session ngay ở bước yêu cầu; nhánh đổi mật khẩu không kiểm tra mã đã được xác minh.
- **Tái hiện:** nhập email của tài khoản khác, rồi gửi thẳng hai trường mật khẩu mới, bỏ qua bước nhập mã.
- **Cách sửa:** token một lần, có hạn, giới hạn số lần thử; chỉ cho đổi sau khi server ghi nhận đã xác minh.

### SEC-04 · CRITICAL · Người dùng tự nâng quyền

- **Vị trí:** EditProfileServlet.java dòng 44–51.
- **Nguyên nhân:** roleId lấy từ tham số `role` của trình duyệt (ô readonly không bảo vệ được).
- **Tái hiện:** gửi form hồ sơ với role = Admin.
- **Cách sửa:** cập nhật hồ sơ không bao giờ nhận role.

### Các lỗ hổng còn lại

| ID | Lỗ hổng | Mức | Bằng chứng | Cách sửa |
| --- | --- | --- | --- | --- |
| SEC-05 | Bí mật công khai trong repo | CRITICAL | Constants.java 14–16, Email.java 27, DBContext.java 35, context.xml (dùng tài khoản sa, mật khẩu yếu) | Thu hồi và cấp lại; dùng biến môi trường; tài khoản DB quyền tối thiểu |
| SEC-06 | Mật khẩu dạng thường | HIGH | Cột password, data.sql, cookie cUPass (LoginServlet 158–169) | Argon2id hoặc BCrypt; không lưu mật khẩu ở cookie |
| SEC-07 | Stored XSS | HIGH | admin\_users.jsp 77 in họ tên do người dùng nhập, không escape; không thấy c:out trong JSP | c:out hoặc fn:escapeXml ở mọi nơi |
| SEC-08 | Không chống CSRF, đổi dữ liệu bằng GET | HIGH | Xóa user/sản phẩm qua liên kết; checkout method GET | Chỉ POST kèm CSRF token |
| SEC-09 | Image chạy đã hết hỗ trợ | HIGH | tomcat:8.0.27-jre8, chạy quyền root | Tomcat và Java còn hỗ trợ, user không phải root |
| SEC-10 | Phiên yếu | MEDIUM | Không đổi session ID khi đăng nhập; đăng xuất chỉ xóa thuộc tính account | changeSessionId và invalidate |
| SEC-11 | Mã OTP yếu, lộ email tồn tại | MEDIUM | java.util.Random, không hạn dùng; thông báo EXIST / NOT EXIST | SecureRandom, thông báo chung, rate limit |
| SEC-12 | OAuth thiếu kiểm tra | MEDIUM | Không có state; không kiểm tra verified\_email | Thêm state và kiểm tra email đã xác minh |

## 7. Vi phạm nguyên tắc thiết kế

| Nguyên tắc | Bằng chứng | Hệ quả |
| --- | --- | --- |
| SRP | CheckoutServlet vừa tính tiền, lưu đơn, gửi mail, trừ kho, ghi cookie | Khó test, dễ sinh BUG-02 và BUG-04 |
| DRY | Đoạn ánh xạ ResultSet sang ProductDTO lặp nhiều lần trong ProductDAO; ba filter cùng khung mã | Sửa một nơi, quên nơi khác |
| DIP, Low Coupling | Servlet `new` DAO; DAO kế thừa DBContext | Không thay được CSDL khi test, không chung transaction |
| Separation of Concerns | DAO sắp xếp và lọc trong bộ nhớ; servlet chứa nghiệp vụ | Hiệu năng kém |
| High Cohesion | Email chứa SMTP, mật khẩu và mẫu HTML | Lộ bí mật, khó sửa |
| KISS, YAGNI | Filter còn nguyên mã sinh tự động của NetBeans; hàm main thử nghiệm trong DAO | Mã thừa che lỗi thật, như SEC-01 |
| OCP, LSP, ISP | Chưa thấy vi phạm đáng kể (gần như không dùng kế thừa đa hình hay interface) | Không cần thêm trừu tượng |

## 8. Đánh giá cơ sở dữ liệu

| Hạng mục | Hiện trạng | Đề xuất |
| --- | --- | --- |
| Khóa | Users lấy username làm PK; id không UNIQUE nhưng được dùng để xóa | id làm PK, username và email UNIQUE |
| Ràng buộc | Không có CHECK cho giá, tồn kho, số lượng | CHECK >= 0 hoặc > 0 |
| Quan hệ | Xóa cứng Product hoặc Type sẽ CASCADE xóa OrderItem | Không cascade vào lịch sử đơn |
| Kiểu tiền | price là money, totalprice DECIMAL(10,2), discount FLOAT, Java dùng double | DECIMAL(19,0) cho VND và BigDecimal. DECIMAL(10,2) tối đa khoảng 99,9 triệu, một đơn GPU có thể vượt |
| Đơn hàng | status kiểu BIT; không lưu địa chỉ giao, tên sản phẩm lúc mua | Trạng thái nhiều bước, snapshot đầy đủ |
| Giao dịch, đồng thời | Không có | Xem thiết kế checkout bên dưới |
| Chỉ mục | Chỉ có chỉ mục từ khóa chính | Thêm cho khóa ngoại và cột lọc |
| Truy vấn | N+1, mỗi truy vấn một kết nối mới | JOIN, phân trang trong SQL, connection pool |
| Script | DROP TABLE trực tiếp, không quản phiên bản | Migration có phiên bản |

## 9. Kiểm thử và QA

Hiện không có test tự động. Bộ test tối thiểu cho GPUShop:

| ID | Loại | Kịch bản | Kết quả mong đợi |
| --- | --- | --- | --- |
| T-01 | Security | Khách và user thường gọi mọi URL /admin/\* | Bị chặn, dữ liệu không đổi |
| T-02 | Security | Đổi mật khẩu khi chưa xác minh mã | Từ chối |
| T-03 | Security | Gửi kèm role hoặc giá trong form | Bị bỏ qua |
| T-04 | Unit | Số lượng âm, 0, vượt tồn | Từ chối |
| T-05 | Integration | Hai luồng mua chiếc GPU cuối cùng | Đúng một đơn thành công |
| T-06 | Integration | Lỗi giữa checkout | Rollback toàn bộ |
| T-07 | Integration | Gửi lại cùng yêu cầu đặt hàng hoặc callback thanh toán | Không tạo trùng |
| T-08 | Database | Chạy migration trên CSDL trống và bản trước | Thành công |
| T-09 | Regression | Hai session thao tác giỏ xen kẽ | Không trộn giỏ |

## 10. Lộ trình cải thiện

| Ưu tiên | Việc cần làm |
| --- | --- |
| P0 | Thu hồi bí mật; phân quyền chặn mặc định; hash mật khẩu; checkout có transaction và kiểm tra số lượng; bỏ static giỏ hàng |
| P1 | Tầng Service, mô hình dữ liệu GPU, máy trạng thái đơn hàng, xử lý lỗi tập trung, XSS và CSRF |
| P2 | Maven, Flyway, CI, test, cấu hình tập trung, log có cấu trúc |
| P3 | Connection pool, chỉ mục, phân trang trong SQL, cache danh mục |
| P4 | Dọn mã sinh tự động, đặt tên, giao diện |

## 11. Đánh giá cuối

- **Giữ:** mô hình MVC2, PreparedStatement, lưu giá lúc mua, xóa mềm, một phần giao diện JSP.
- **Sửa:** phân quyền, xác thực, checkout, giỏ hàng, quản lý bí mật.
- **Thiết kế lại:** CSDL, tầng nghiệp vụ, build và triển khai.
- **Bỏ:** size và colors, lưu mật khẩu ở cookie, JAR chép tay, build/ trong Git, hàm main thử nghiệm.

## 12. Thiết kế kiến trúc GPUShop (đề xuất, chờ bạn duyệt)

**Giả định cần xác nhận:** bán lẻ GPU cho khách tại Việt Nam, giá VND, một kho, nhóm phát triển nhỏ, thanh toán COD và một cổng trực tuyến (ví dụ VNPay), triển khai bằng Docker trên một máy chủ.

### 12.1. Ba hướng tiếp cận

| Hướng | Được | Mất |
| --- | --- | --- |
| **A. Modular monolith: Servlet/JSP/JDBC, thêm Service (đề xuất)** | Đúng CLAUDE.md, tận dụng kiến thức PRJ301, ít thành phần | Tự viết transaction, CSRF, phân quyền nên phải test kỹ |
| B. Spring Boot + Thymeleaf | Bảo mật và transaction có sẵn | Phải học framework mới, gần như viết lại toàn bộ |
| C. Microservices + SPA | Mở rộng độc lập từng phần | Quá phức tạp so với nhu cầu hiện tại |

Nếu đồ án hoặc khách hàng không bắt buộc Servlet, hướng B đáng cân nhắc.

### 12.2. Công nghệ đề xuất

| Lớp | Lựa chọn | Lý do |
| --- | --- | --- |
| Runtime | Java 21 LTS, Tomcat 11.0 (jakarta.\*) | Tomcat 8.0 hết hỗ trợ từ 2018; 9.0.x dừng ngày 31/03/2027 |
| View | JSP, JSTL, Bootstrap, fetch/AJAX | Giữ kỹ năng hiện có |
| Dữ liệu | SQL Server 2022 trở lên, mssql-jdbc, HikariCP | Driver còn hỗ trợ, có pool |
| Schema | Flyway | Migration dạng SQL thuần, có lịch sử |
| Build | Maven (thay Ant/NetBeans) | Quản lý thư viện, chạy được trên CI |
| Bảo mật | BCrypt hoặc Argon2id | Theo CLAUDE.md |
| Kiểm thử, log | JUnit 5, Testcontainers, SLF4J + Logback | Test trên SQL Server thật |

Jakarta khác gói javax, nên mã lấy từ ClothesShop phải đổi import.

### 12.3. Phân lớp và module

Luồng xử lý: **Filter → Controller → Service → Repository (DAO) → SQL Server**.

```mermaid
flowchart TD
    B["Trình duyệt: JSP, fetch/AJAX (HTTPS)"] --> F["Filter: UTF-8, xác thực, phân quyền, CSRF"]
    F --> C["Controller (Servlet): kiểm tra tham số, forward / redirect"]
    C --> S["Service: quy tắc nghiệp vụ, ranh giới transaction"]
    S --> R["Repository (JDBC + HikariCP): PreparedStatement"]
    R --> D[("SQL Server: CHECK, UNIQUE")]
    S --> E["Dịch vụ ngoài: email, cổng thanh toán"]
    E -- "callback thanh toán" --> C
    W["Flyway: migration khi phát hành"] --> D
```

- **Filter:** UTF-8, header bảo mật, xác thực, phân quyền theo tiền tố URL (`/admin/*`, `/account/*`), CSRF.
- **Controller:** đọc và kiểm tra tham số, gọi Service, forward hoặc redirect (Post/Redirect/Get).
- **Service:** quy tắc nghiệp vụ và ranh giới transaction.
- **Repository:** chỉ chứa SQL, nhận `Connection` từ Service, try-with-resources, không nuốt lỗi.
- **Model:** dùng BigDecimal cho tiền; không đưa password hash vào session.

Cấu trúc gói chia theo nghiệp vụ: `com.gpushop.{catalog, identity, cart, order, inventory, payment, warranty, admin, common}`. Mỗi module chỉ gọi module khác qua Service. Đối tượng được lắp ráp một lần trong `ServletContextListener`, chưa cần framework DI.

### 12.4. Mô hình dữ liệu cho GPU

| Bảng | Cột chính | Ghi chú |
| --- | --- | --- |
| users | id, username, email (UNIQUE), password\_hash, role, status |  |
| addresses | user\_id, người nhận, điện thoại, địa chỉ |  |
| brands | id, name | ASUS, MSI, Gigabyte... |
| gpu\_chips | id, vendor, model, architecture | NVIDIA, AMD, Intel |
| products | id, sku (UNIQUE), brand\_id, chip\_id, name, price, warranty\_months, status | price >= 0 |
| gpu\_specs | product\_id, vram\_gb, memory\_type, bus\_width, tdp\_w, psu\_min\_w, length\_mm, slot\_width, power\_connector, ports | Lọc và kiểm tra tương thích |
| product\_images | product\_id, url, position | Thay chuỗi ảnh ghép bằng dấu cách |
| inventory | product\_id, on\_hand, reserved | CHECK 0 <= reserved <= on\_hand |
| stock\_movements | product\_id, delta, reason, order\_id | Sổ kho, chỉ thêm |
| serial\_units | serial\_no (UNIQUE), product\_id, order\_item\_id, status | Bảo hành, đổi trả |
| carts, cart\_items | user\_id; product\_id, quantity | Khách vãng lai dùng session |
| orders | id, user\_id, status, total, địa chỉ snapshot, idempotency\_key (UNIQUE) | DECIMAL(19,0) |
| order\_items | order\_id, product\_id, sku, tên, unit\_price, quantity | Snapshot, không cascade |
| order\_status\_history | order\_id, từ, sang, người đổi, thời điểm | Truy vết |
| payments | order\_id, method, amount, status, provider\_txn\_id (UNIQUE) | Chống ghi nhận trùng |

### 12.5. Luồng checkout và trạng thái đơn

1. Nhận POST có CSRF token và idempotency key; không nhận giá hay user ID từ form.
2. Mở transaction; đọc giỏ và giá hiện hành từ CSDL.
3. Với từng món, theo thứ tự product\_id để giảm deadlock: `UPDATE inventory SET reserved = reserved + ? WHERE product_id = ? AND on_hand - reserved >= ?`. Không cập nhật được dòng nào thì rollback cả đơn.
4. Thêm orders (lấy ID từ chính lệnh INSERT), order\_items, payments, stock\_movements; xóa giỏ.
5. Commit, sau đó mới gửi email.
6. Callback thanh toán: kiểm tra chữ ký và số tiền, xử lý đúng một lần theo mã giao dịch.

Trạng thái: PENDING\_PAYMENT → PAID → PACKING → SHIPPED → COMPLETED; đơn COD bắt đầu ở CONFIRMED. Hủy chỉ được trước SHIPPED và phải trả lại hàng giữ chỗ. Đơn online quá hạn thanh toán thì tự hủy. Xuất kho (giảm on\_hand và reserved, gán serial) khi chuyển sang SHIPPED. Hoàn tiền đi theo luồng riêng.

## 13. Quy trình cập nhật CSDL lâu dài

### 13.1. Quy ước

- Mọi thay đổi schema là một file trong `src/main/resources/db/migration`: `V1__baseline.sql`, `V2__add_serial_units.sql`; view và procedure dùng `R__`.
- File đã áp dụng ở môi trường dùng chung thì không sửa; sai thì viết migration mới.
- Dữ liệu mẫu để riêng, chỉ chạy ở dev. Script chính không có DROP DATABASE hay DROP TABLE tùy tiện.
- Hai tài khoản: `gpushop_migrator` (DDL) và `gpushop_app` (chỉ DML cần thiết). Không dùng sa.

### 13.2. Đổi schema không làm hỏng phiên bản đang chạy (expand–contract)

Ví dụ đổi `full_name` thành `first_name`, `last_name`:

| Phát hành | CSDL | Ứng dụng |
| --- | --- | --- |
| N (mở rộng) | Thêm cột mới cho phép NULL | Ghi cả hai, đọc cột cũ |
| N+1 (chuyển) | Backfill theo lô, kiểm tra số dòng | Đọc cột mới |
| N+2 (thu hẹp) | Xóa cột cũ, thêm NOT NULL | Chỉ dùng cột mới |

### 13.3. Các bước cho mỗi thay đổi

1. Viết migration và cách xử lý nếu thất bại.
2. CI chạy trên CSDL trống và trên bản ở phiên bản trước.
3. Chạy thử trên staging với dữ liệu đã ẩn danh; đo thời gian khóa bảng.
4. Người thứ hai review.
5. Backup, kiểm tra file backup dùng được.
6. Chạy `flyway migrate` như một bước riêng trước khi đổi ứng dụng, chỉ sau khi người phụ trách đồng ý.
7. Kiểm tra số dòng, ràng buộc, log lỗi.

**Khi lỗi:** ưu tiên sửa tiến bằng migration mới. Chỉ khôi phục từ backup khi dữ liệu đã hỏng, vì sẽ mất giao dịch phát sinh sau thời điểm backup.

**Sao lưu gợi ý:** full hằng ngày, differential vài giờ một lần, log mỗi 15 phút (cần recovery model FULL); lưu một bản ngoài máy chủ; diễn tập khôi phục mỗi quý.

## 14. Quy trình cập nhật ứng dụng lâu dài

### 14.1. Phát triển và phát hành

- Nhánh `main` luôn triển khai được; mỗi việc một nhánh ngắn, gộp qua pull request.
- Review theo CLAUDE.md: hiểu, phân tích, báo cáo, đề xuất, làm, test, xác minh.
- CI bắt buộc: build, unit test, integration test, quét bí mật, quét thư viện lỗi thời.
- Đánh phiên bản MAJOR.MINOR.PATCH, ghi CHANGELOG. Build image một lần, đưa đúng image đó từ staging lên production.
- Secret nằm ở biến môi trường hoặc kho bí mật, không nằm trong image.

### 14.2. Triển khai và lùi phiên bản

1. Triển khai lên staging, chạy smoke test: đăng nhập, lọc GPU, thêm giỏ, đặt đơn thử.
2. Backup và chạy migration.
3. Chạy image mới, gọi `/health` (ứng dụng và CSDL). Với một máy chủ, chấp nhận gián đoạn ngắn.
4. Theo dõi tỉ lệ lỗi, đơn thất bại, tồn kho bất thường.
5. Lỗi thì quay về tag image trước; nhờ expand–contract, mã cũ vẫn chạy với schema mới.

### 14.3. Lịch bảo trì

| Chu kỳ | Việc |
| --- | --- |
| Hằng tuần | Xem log lỗi, đối soát đơn và thanh toán |
| Hằng tháng | Cập nhật bản vá Java, Tomcat, thư viện, image |
| Hằng quý | Diễn tập khôi phục, rà quyền và chỉ mục |
| Hằng năm | Đánh giá phiên bản Java, Tomcat, SQL Server |
| Khẩn cấp | Nhánh hotfix từ tag đang chạy, vẫn qua CI, sau đó gộp lại main |

### 14.4. Các giai đoạn thực hiện

| Giai đoạn | Kết quả | Điều kiện hoàn tất |
| --- | --- | --- |
| 0. Nền móng | Repo mới, Maven, Docker Compose, Flyway V1, CI | Build và migration xanh |
| 1. Định danh | Đăng ký, đăng nhập, phân quyền, CSRF | T-01 đến T-03 đạt |
| 2. Danh mục | Sản phẩm GPU, lọc, admin | Phân trang trong SQL |
| 3. Mua hàng | Giỏ, checkout, tồn kho | T-04 đến T-09 đạt |
| 4. Thanh toán và bảo hành | Cổng thanh toán sandbox, serial | Callback lặp không trùng |
| 5. Vận hành | Backup, giám sát, thống kê | Khôi phục thử thành công |

## 15. Cần bạn quyết định

1. Chọn hướng A, B hay C.
2. Đây là đồ án môn học hay sẽ bán thật.
3. Có thanh toán trực tuyến trong phiên bản đầu không.
4. Một kho hay nhiều kho, có cần theo dõi serial từ đầu không.
