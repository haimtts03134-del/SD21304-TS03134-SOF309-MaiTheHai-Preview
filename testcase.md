# TÀI LIỆU ĐẶC TẢ TEST CASE — MINI SHOP (`testcase.md`)

> **Nguồn căn cứ nghiệp vụ:** [`BUSINESS_RULES.md`](./BUSINESS_RULES.md) (`BR-AUTH-01..02`, `BR-PROD-01..03`, `BR-DISC-01..03`) và [`README.md`](./README.md).
> **Kỹ thuật thiết kế kiểm thử áp dụng:** Phân vùng tương đương (Equivalence Partitioning), Phân tích giá trị biên (Boundary Value Analysis), và Kiểm thử tiêu cực (Negative Testing).
> **Ghi chú trạng thái:** Kết quả bên dưới được cập nhật trung thực từ thực thi tự động thực tế (`mvn test -Pjunit`, `mvn test -Ptestng`, `mvn test -Pselenium`). Các trường hợp `Fail` phản ánh lỗi thật trong mã nguồn DEV (`src/main/`) khi đối chiếu với đặc tả chuẩn [`BUSINESS_RULES.md`](./BUSINESS_RULES.md).

---

## Tổng quan phân bổ Test Case (Tổng: 38 Test Cases)

| Phần kiểm thử | Công cụ / Tầng | Phạm vi nghiệp vụ & Group | Số lượng thiết kế | Yêu cầu tối thiểu |
| :--- | :--- | :--- | :---: | :---: |
| **1. Unit Test** | JUnit 5 (Tầng `Service`) | `AuthService`, `ProductService`, `DiscountService` (`BR-AUTH-01..02`, `BR-PROD-02..03`, `BR-DISC-01..03`) | **18** (`TC_JU_01` → `TC_JU_18`) | $\ge 12$ |
| **2. Integration & Group Test** | TestNG (Tầng `Servlet`) | `LoginServlet`, `RegisterServlet`, `ProductServlet` (**`4` `smoke`** + **`6` `regression`**) | **10** (`TC_TN_01` → `TC_TN_10`) | $\ge 8$ ($\ge 3$ `smoke`) |
| **3. E2E UI Automation Test** | Selenium WebDriver (Các trang `JSP`) | **`3`** `/register`, **`3`** `/login` & Auth Guard, **`4`** `/products` CRUD + Search | **10** (`TC_SE_01` → `TC_SE_10`) | $\ge 8$ |
| **Tổng cộng** | **3 bộ kiểm thử** | **Phủ đủ `BR-AUTH`, `BR-PROD`, `BR-DISC`** | **38** | **$\ge 28$** |

---

## 1. Phần JUnit 5 — Unit Test (Tầng Service)
*Phạm vi: `AuthService`, `ProductService`, `DiscountService` (`DataStore.getInstance().reset()` trước mỗi test case).*

| Mã TC | Mã BR | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | BR-AUTH-01 | Đăng nhập thành công với tài khoản active | `AuthService.login` | `username="admin"`, `password="Admin@123"` | Trả về đối tượng `User` hợp lệ với `username="admin"`, `role="ADMIN"`, `active=true`. | Pass |
| TC_JU_02 | BR-AUTH-01 | Đăng nhập thất bại khi `username` hoặc `password` rỗng/`null` | `AuthService.login` | `("", "Admin@123")`, `(null, "Admin@123")`, `("admin", "")`, `("admin", null)` | Ném `IllegalArgumentException` (không cho phép để trống thông tin đăng nhập). | Pass |
| TC_JU_03 | BR-AUTH-01 | Đăng nhập thất bại khi tài khoản bị khóa | `AuthService.login` | `username="lockeduser"`, `password="Lock@123"` (`active=false`) | Ném `IllegalStateException` ("Tai khoan da bi khoa"). | Pass |
| TC_JU_04 | BR-AUTH-01 | Đăng nhập thất bại khi sai mật khẩu (phân biệt hoa/thường) | `AuthService.login` | `username="admin"`, `password="admin@123"` | Ném `IllegalArgumentException` ("Mat khau khong chinh xac"). | Pass |
| TC_JU_05 | BR-AUTH-02 | Đăng ký thành công tại giá trị biên hợp lệ | `AuthService.register` | `username="user"` (4 ký tự), `email="user01@fpt.edu.vn"`, `password="Abc123"` (6 ký tự, có chữ hoa + số), `confirmPassword="Abc123"` | Tạo `User` mới thành công với `role="USER"`, `active=true`, lưu vào `DataStore`. | Pass |
| TC_JU_06 | BR-AUTH-02 | Đăng ký thất bại khi vi phạm ràng buộc & giá trị biên `username`/`email`/`password`/`confirmPassword` | `AuthService.register` & `AuthService.isValidPassword` (`@ParameterizedTest`) | `username`: `"abc"` (3 ký tự), 21 ký tự, `"user@1"` (ký tự đặc biệt), `"ADMIN"` (trùng không phân biệt hoa/thường); `email`: `"abc@"`, `"admin@minishop.vn"` (trùng); `password`: `"Abc12"` (5 ký tự), `"abcdef1"` (thiếu chữ hoa), `"Abcdef"` (thiếu số); `confirmPassword` không khớp | `AuthService.register` ném `IllegalArgumentException` cho từng trường hợp vi phạm; `AuthService.isValidPassword` trả về `false` với mật khẩu không hợp lệ. | Pass |
| TC_JU_07 | BR-PROD-02 | Thêm mới sản phẩm thành công & tự chuẩn hóa `code` viết hoa tại biên hợp lệ | `ProductService.create` | `code="sp005"`, `name="Cap"` (3 ký tự), `price=1000`, `quantity=0`, `category="Phu kien"` | Tạo `Product` mới thành công với `code="SP005"` (tự động viết hoa), `price=1000`, `quantity=0`. | Pass |
| TC_JU_08 | BR-PROD-02 | Thêm mới sản phẩm thất bại khi trùng `code` đã tồn tại | `ProductService.create` | `code="sp001"`, `name="Ban phim moi"`, `price=500000`, `quantity=10`, `category="Phu kien"` | Ném `IllegalArgumentException` do trùng mã sản phẩm `SP001`. | Pass |
| TC_JU_09 | BR-PROD-02 | Thêm mới sản phẩm thất bại khi vi phạm giá trị biên `code`/`name`/`price`/`quantity`/`category` | `ProductService.create` | `name="AB"` (2 ký tự) hoặc 101 ký tự; `price=0` hoặc `1_000_000_001`; `quantity=-1` hoặc `10_001`; `code=""` hoặc `category=""` | Ném `IllegalArgumentException` tương ứng cho mọi đầu vào ngoài biên hợp lệ. | Pass |
| TC_JU_10 | BR-PROD-02 | Cập nhật sản phẩm thành công khi giữ nguyên mã của chính mình tại biên tối đa | `ProductService.update` | `id=1`, `code="SP001"`, `name="Keychron K2 Pro"`, `price=1_000_000_000`, `quantity=10_000`, `category="Phu kien"` | Cập nhật thành công sản phẩm ID `1` giữ nguyên mã `SP001`, giá `1_000_000_000`, số lượng `10_000`. | Pass |
| TC_JU_11 | BR-PROD-03 | Tìm kiếm sản phẩm theo `code`/`name`/`category` không phân biệt hoa/thường và `keyword` rỗng | `ProductService.search` | `"phu kien"`, `"sp002"`, `"dell"`, `""` / `null` | `"phu kien"` trả về 2 sản phẩm; `"sp002"` trả về 1 sản phẩm (`SP002`); `"dell"` trả về 1 sản phẩm (`SP003`); `""` / `null` trả về toàn bộ 4 sản phẩm mẫu. | Pass |
| TC_JU_12 | BR-PROD-03 | Xóa sản phẩm theo ID tồn tại và ID không tồn tại | `ProductService.delete` | `id=1` (tồn tại) và `id=999` (không tồn tại) | Với `id=1`: trả về `true` và sản phẩm ID `1` không còn trong `findAll()`. Với `id=999`: trả về `false`. | Pass |
| TC_JU_13 | BR-DISC-01 | Tính giá thất bại khi `unitPrice <= 0` hoặc `quantity <= 0` | `DiscountService.calculateFinalPrice` | `(0, 1, "")`, `(-50000, 2, "")`, `(100000, 0, "")` | Ném `IllegalArgumentException` cho cả 3 bộ đầu vào không hợp lệ. | Pass |
| TC_JU_14 | BR-DISC-02 | Tính giá không giảm số lượng tại biên `quantity = 1` và `quantity = 4`, không coupon | `DiscountService.calculateFinalPrice` | `(100_000, 1, null)` và `(100_000, 4, "")` | `(100_000, 1, null)` trả về `100_000`; `(100_000, 4, "")` trả về `400_000` (giảm 0%). | Pass |
| TC_JU_15 | BR-DISC-02 | Tính giá giảm số lượng 5% (`qty=5, 9`) và 10% (`qty=10`), không coupon | `DiscountService.calculateFinalPrice` | `(100_000, 5, "")`, `(100_000, 9, "")`, `(100_000, 10, "")` | `(100_000, 5, "")` trả về `475_000`; `(100_000, 9, "")` trả về `855_000`; `(100_000, 10, "")` trả về `900_000`. | Pass |
| TC_JU_16 | BR-DISC-03 | Áp mã `SALE10` khi `afterBulk >= 500.000` (dưới trần và chạm trần tối đa `100.000đ`) | `DiscountService.calculateFinalPrice` | `(100_000, 6, "SALE10")` và `(200_000, 10, "SALE10")` | `(100_000, 6, "SALE10")`: `afterBulk=570_000`, giảm `57_000` → trả về `513_000`. `(200_000, 10, "SALE10")`: `afterBulk=1_800_000`, giảm tối đa `100_000` → trả về `1_700_000`. | Pass |
| TC_JU_17 | BR-DISC-03 | Kiểm tra điều kiện ngưỡng `afterBulk >= 500.000` của `SALE10` và `VIP50K` | `DiscountService.calculateFinalPrice` | `(100_000, 5, "SALE10")` và `(100_000, 6, "VIP50K")` | `(100_000, 5, "SALE10")`: `subtotal=500_000` nhưng `afterBulk=475_000 < 500_000` → theo `BR-DISC-03` không giảm thêm, trả về `475_000`. `(100_000, 6, "VIP50K")`: `afterBulk=570_000 >= 500_000` → giảm thẳng `50_000`, trả về `520_000`. | **Fail** *(Actual: `427500.0` — `DiscountService.java` kiểm tra `subtotal >= 500_000` thay vì `afterBulk >= 500_000`)* |
| TC_JU_18 | BR-DISC-03 | Áp mã giảm giá không hợp lệ | `DiscountService.calculateFinalPrice` | `(200_000, 5, "INVALID99")` | Ném `IllegalArgumentException("Ma giam gia khong hop le: INVALID99")`. | Pass |

---

## 2. Phần TestNG — Servlet / Integration & Group Test (Tầng Servlet)
*Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet` (gắn group `smoke` [4 TC] và `regression` [6 TC], cấu hình trong `testng.xml`).*

| Mã TC | Mã BR | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | BR-AUTH-01 | Đăng nhập hợp lệ lưu session và redirect `/products` | `LoginServlet.doPost` | `smoke` | `username="admin"`, `password="Admin@123"` | Lưu `currentUser` vào `HttpSession` và gọi `resp.sendRedirect(contextPath + "/products")`. | Pass |
| TC_TN_02 | BR-AUTH-01 | Đăng nhập thất bại (tài khoản khóa hoặc sai mật khẩu) forward về `login.jsp` | `LoginServlet.doPost` | `regression` | `username="lockeduser"`, `password="Lock@123"` hoặc `admin` / `SaiMatKhau` | Gán attribute `error` và `username`, forward tới `/WEB-INF/views/login.jsp`, không lưu `currentUser` vào session. | Pass |
| TC_TN_03 | BR-AUTH-02 | Hiển thị thông báo đăng ký thành công khi truy cập `/login?registered=true` | `LoginServlet.doGet` | `regression` | `registered="true"` | Gán attribute `success` và forward tới `/WEB-INF/views/login.jsp`. | Pass |
| TC_TN_04 | BR-AUTH-02 | Đăng ký tài khoản hợp lệ redirect `/login?registered=true` | `RegisterServlet.doPost` | `smoke` | `username="newuser"`, `email="newuser@fpt.edu.vn"`, `password="Pass@123"`, `confirmPassword="Pass@123"` | Gọi `authService.register(...)` thành công và gọi `resp.sendRedirect(contextPath + "/login?registered=true")`. | Pass |
| TC_TN_05 | BR-AUTH-02 | Đăng ký thất bại khi dữ liệu không hợp lệ forward về `register.jsp` | `RegisterServlet.doPost` | `regression` | `email="sai-dinh-dang"` hoặc `confirmPassword` không khớp | Gán attribute `error`, giữ lại `username` và `email`, forward tới `/WEB-INF/views/register.jsp`. | Pass |
| TC_TN_06 | BR-PROD-01 | Truy cập `GET /products` khi chưa đăng nhập bị chuyển hướng về `/login` | `ProductServlet.doGet` | `smoke` | `session == null` hoặc session thiếu `currentUser` | Gọi `resp.sendRedirect(contextPath + "/login")` và không gọi `ProductService`. | Pass |
| TC_TN_07 | BR-PROD-01 | Truy cập `GET /products` khi đã đăng nhập kèm từ khóa tìm kiếm | `ProductServlet.doGet` | `smoke` | Session có `currentUser`, `keyword="Phu kien"` | Gọi `productService.search("Phu kien")`, gán attribute `products` & `keyword`, forward tới `/WEB-INF/views/products.jsp`. | Pass |
| TC_TN_08 | BR-PROD-01 | Gửi `POST /products` khi chưa đăng nhập phải bị chặn về `/login` | `ProductServlet.doPost` | `regression` | `session == null`, payload tạo sản phẩm mới | Theo `BR-PROD-01`, phải gọi `resp.sendRedirect(contextPath + "/login")` và **không** được gọi `productService.create(...)`. | **Fail** *(Actual: `ProductServlet.doPost` thiếu kiểm tra `isAuthenticated(req)`, không gọi `sendRedirect` mà xử lý thẳng)* |
| TC_TN_09 | BR-PROD-02 | Gửi `POST /products` khi đã đăng nhập (thêm mới hợp lệ & lỗi định dạng số) | `ProductServlet.doPost` | `regression` | Session có `currentUser`: (1) `id=""`, dữ liệu hợp lệ; (2) `price="abc"` | (1) Gọi `productService.create(...)`, gán `success`; (2) Bắt lỗi định dạng số, gán `error`; cả 2 forward về `/WEB-INF/views/products.jsp`. | Pass |
| TC_TN_10 | BR-PROD-03 | Xử lý xóa sản phẩm qua `GET /products?action=delete` (ID tồn tại & không tồn tại) | `ProductServlet.doGet` | `regression` | Session có `currentUser`: `action="delete"`, `id="1"` và `id="999"` | Với `id=1`: gán `success`; với `id=999`: gán `error`; đều forward tới `/WEB-INF/views/products.jsp`. | Pass |

---

## 3. Phần Selenium — E2E UI Automation Test (Các trang JSP)
*Phạm vi: Kiểm thử giao diện đầu-cuối (Page Object Model) cho `/register` (`3` TC), `/login` & phân quyền (`3` TC), `/products` CRUD + Tìm kiếm (`4` TC).*

| Mã TC | Mã BR | Tên Test Case | Trang / Page Object | Các bước thực hiện | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | BR-AUTH-02 | Đăng ký tài khoản hợp lệ thành công trên giao diện | `RegisterPage` → `LoginPage` | 1. Mở `/register`.<br>2. Nhập hợp lệ `#username`, `#email`, `#password`, `#confirmPassword`.<br>3. Bấm `#btn-register`. | Chuyển hướng sang `/login?registered=true`, hiển thị thông báo thành công `#success-msg`. | Pass |
| TC_SE_02 | BR-AUTH-02 | Đăng ký thất bại khi mật khẩu yếu hoặc xác nhận mật khẩu không khớp | `RegisterPage` | 1. Mở `/register`.<br>2. Nhập `#username`, `#email` hợp lệ, nhập `#password` thiếu chữ hoa/số hoặc `#confirmPassword` khác `#password`.<br>3. Bấm `#btn-register`. | Ở lại `/register`, hiển thị thông báo lỗi tại `#error-msg` và giữ lại dữ liệu `#username`, `#email`. | Pass |
| TC_SE_03 | BR-AUTH-02 | Đăng ký thất bại khi sai định dạng email hoặc trùng tài khoản đã tồn tại | `RegisterPage` | 1. Mở `/register`.<br>2. Nhập `#username="admin"` hoặc `#email` sai định dạng, nhập `#password`, `#confirmPassword` hợp lệ.<br>3. Bấm `#btn-register`. | Ở lại `/register`, hiển thị thông báo lỗi tại `#error-msg`. | Pass |
| TC_SE_04 | BR-AUTH-01 | Đăng nhập thành công với tài khoản active | `LoginPage` → `ProductPage` | 1. Mở `/login`.<br>2. Nhập `#username="admin"`, `#password="Admin@123"`.<br>3. Bấm `#btn-login`. | Chuyển hướng sang `/products`, hiển thị lời chào `#welcome-user` và bảng `#product-table`. | Pass |
| TC_SE_05 | BR-AUTH-01 | Đăng nhập thất bại khi dùng tài khoản bị khóa hoặc sai mật khẩu | `LoginPage` | 1. Mở `/login`.<br>2. Nhập `#username="lockeduser"`, `#password="Lock@123"` (hoặc sai mật khẩu).<br>3. Bấm `#btn-login`. | Ở lại `/login`, hiển thị thông báo lỗi `#error-msg` và giữ lại giá trị `#username`. | Pass |
| TC_SE_06 | BR-PROD-01 | Chưa đăng nhập truy cập `/products` bị chặn và chuyển về `/login` | `ProductPage` → `LoginPage` | 1. Trong phiên trình duyệt chưa đăng nhập, truy cập trực tiếp URL `/products`. | Hệ thống tự động chuyển hướng về `/login`, hiển thị biểu mẫu `#login-form`. | Pass |
| TC_SE_07 | BR-PROD-02 | Thêm mới sản phẩm hợp lệ trên giao diện `/products` | `ProductPage` | 1. Đăng nhập thành công vào `/products`.<br>2. Nhập `#product-code="SP099"`, `#product-name`, `#product-price`, `#product-quantity`, `#product-category`.<br>3. Bấm `#btn-save`. | Hiển thị `#success-msg` và bảng `#product-table` xuất hiện dòng sản phẩm mới `tr[data-product-code="SP099"]`. | Pass |
| TC_SE_08 | BR-PROD-03 | Tìm kiếm sản phẩm theo từ khóa trên `/products` | `ProductPage` | 1. Tại `/products`, nhập từ khóa hợp lệ (vd: `"Keychron"` hoặc `"Phu kien"`) vào `#search-input`.<br>2. Bấm `#btn-search`.<br>3. Xóa rỗng `#search-input` và bấm `#btn-search` lại. | Khi có từ khóa: `#product-table` chỉ hiển thị các dòng khớp. Khi từ khóa rỗng: hiển thị lại toàn bộ danh sách sản phẩm. | Pass |
| TC_SE_09 | BR-PROD-02 | Cập nhật thông tin sản phẩm hiện có trên `/products` | `ProductPage` | 1. Tại `/products`, bấm nút sửa `#btn-edit-1`.<br>2. Thay đổi giá trị trên `#product-name`, `#product-price`, `#product-quantity`, `#product-category` (giữ `#product-code="SP001"`).<br>3. Bấm `#btn-save`. | Hiển thị `#success-msg` cập nhật thành công; dòng sản phẩm ID `1` trong `#product-table` hiển thị thông tin mới và không sinh thêm dòng trùng lặp. | **Fail** *(Actual: Báo lỗi `Ma san pham da ton tai: SP001` do `products.jsp` gửi `name="productId"` còn `ProductServlet.doPost` đọc `id`)* |
| TC_SE_10 | BR-PROD-03 | Xóa sản phẩm trên `/products` | `ProductPage` | 1. Tại `/products`, bấm nút xóa `#btn-delete-4` tại dòng sản phẩm ID `4`. | Hiển thị `#success-msg` xóa thành công và dòng sản phẩm ID `4` (`SP004`) không còn trong `#product-table`. | Pass |
