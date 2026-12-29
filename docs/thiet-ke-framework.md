# Tài liệu thiết kế: OrangeHRM Automation Framework

Cập nhật 29/12/2026, theo kết quả PoC. Cách cài đặt và chạy: xem [README](../README.md).

## 1. Mục tiêu và phạm vi

Framework kiểm thử tự động giao diện web, dễ mở rộng thêm module và áp dụng lại được cho web app khác.

| Mục | Nội dung |
|---|---|
| Ứng dụng thử nghiệm | Site demo công khai của OrangeHRM |
| Module | Login, PIM, Admin (User Management), Leave, My Info |
| Số lượng | 30 test case, 31 lượt chạy (Login_02 chạy 2 bộ dữ liệu); 15 case thuộc nhóm smoke |
| Trình duyệt | Chrome, Firefox, Edge; có giao diện hoặc headless |
| Ngoài phạm vi | Test API, mobile, hiệu năng |

Yêu cầu thiết kế:

- Người đọc không biết code vẫn hiểu được kịch bản test.
- Giao diện thay đổi thì chỉ sửa locator ở một chỗ.
- Test độc lập với nhau, tự tạo và tự dọn dữ liệu.
- Test fail phải đủ thông tin để tìm nguyên nhân: ảnh, log, danh sách điểm sai.

## 2. Kiến trúc

```mermaid
flowchart TD
    Suite[testng.xml] --> Runner[Runner: mỗi module một class]
    Runner --> Feature[Feature: kịch bản Gherkin]
    Feature --> Steps[Step definitions: điều phối và verify]
    Steps --> Page[Page Object: thao tác trên trang]
    Page --> Base[BasePage: bọc Selenium và component]
    Base --> Selenium[Selenium WebDriver]
    Page -.-> PageUI[PageUI: locator của trang]
    Base -.-> BaseUI[BasePageUI: locator dùng chung]
    Hooks[Hooks: mở, đóng, dọn dữ liệu] --> Driver[DriverFactory]
    Driver --> Selenium
    Steps -.-> Context[TestContext và ScenarioContext]
    Hooks -.-> Context
```

Nét liền là lời gọi, nét đứt là dữ liệu hoặc locator được dùng. Các tầng chỉ gọi từ trên xuống.

| Tầng | Trách nhiệm | Không được làm |
|---|---|---|
| Runner | Khai báo feature, glue, tag, plugin báo cáo | Chứa logic test |
| Feature | Mô tả nghiệp vụ bằng Given/When/Then | Nhắc locator, thao tác kỹ thuật |
| Step definitions | Gọi page object, verify kết quả | Gọi Selenium API |
| Page Object | Thao tác và đọc giá trị trên một trang | Assert, viết locator trực tiếp |
| PageUI | Hằng chuỗi locator | Chứa logic, dữ liệu test |
| BasePage | Chờ, click, nhập, component dùng chung | Chứa nghiệp vụ của một trang |
| DriverFactory | Tạo và đóng trình duyệt | Biết về test case |

## 3. Quyết định thiết kế

| Chủ đề | Lựa chọn | Lý do |
|---|---|---|
| Kịch bản | Cucumber chạy bằng TestNG | Kịch bản đọc được như tài liệu, vẫn dùng được suite của TestNG |
| Page | Tách Page Object và PageUI | Đổi giao diện chỉ sửa file locator |
| Element | Hàm component theo label, ví dụ `inputToTextboxByLabel("Employee Id", ...)` | Form của OrangeHRM có cấu trúc giống nhau, không phải khai báo locator cho từng ô |
| Khởi tạo page | `PageGenerator.getPage(Class<T>, driver)` bằng Generic và Reflection | Thêm page mới không phải viết thêm hàm khởi tạo |
| Driver | Factory, enum `BrowserList`, `ThreadLocal`; Selenium Manager tự tải driver | Đổi trình duyệt bằng tham số, không cần thư viện quản lý driver |
| Cấu hình | `config.properties`, tham số `-D` được ưu tiên | Chạy ở máy và trên CI dùng chung code |
| Chờ | Chỉ explicit wait, timeout lấy từ config | Tránh chờ thừa và lỗi khó đoán khi trộn với implicit wait |
| Chia sẻ dữ liệu | PicoContainer truyền `TestContext` mới cho mỗi scenario | Các scenario không dùng chung trạng thái |
| Báo cáo | Allure và Log4j2 | Có từng step, ảnh khi fail, lịch sử chạy lại |

## 4. Thành phần chính

### 4.1 Locator

Locator là chuỗi có tiền tố `css=`, `xpath=`, `id=`, `name=` hoặc `class=`. `BasePage.getByLocator` tách tiền tố và tạo `By`.
Locator động dùng `%s`, giá trị được điền khi gọi hàm:

```java
public static final String BUTTON_BY_TEXT = "xpath=//button[normalize-space()='%s']";
```

### 4.2 Chuyển trang

Hàm mở menu nhận class của trang đích và trả về đúng kiểu đó:

```java
dashboardPage.openSidebarMenu("PIM", EmployeeListPageObject.class);
```

Bên trong, hàm lần lượt chờ: thẻ `html` của trang cũ bị thay, tiêu đề trang mới hiện ra, các icon loading biến mất.

### 4.3 Vòng đời một scenario

```mermaid
sequenceDiagram
    participant H as Hooks
    participant S as Steps
    participant P as Page Object
    H->>H: Before: mở trình duyệt, vào url
    S->>P: Given: tạo dữ liệu
    S->>P: When: thao tác
    S->>S: Then: ghi kết quả vào SoftAssert
    H->>H: After 3: assertAll
    H->>H: After 2: chụp ảnh nếu fail
    H->>P: After 1: xóa nhân viên (@cleanupEmployee)
    H->>H: After 0: đóng trình duyệt
```

- `@After` có order lớn chạy trước. Hook ném lỗi thì các hook sau vẫn chạy, nên trình duyệt luôn được đóng.
- Mọi bước Then ghi vào `SoftAssert`, `assertAll()` gọi một lần ở cuối: một lần chạy thấy hết các điểm sai.
- Đổi lại, ảnh chụp là màn hình cuối scenario, có thể không phải màn hình lúc verify sai.
- Dọn dữ liệu lỗi thì ghi cảnh báo vào log và Allure, không làm fail test.

### 4.4 Dữ liệu test

| Loại | Cách tạo | Ví dụ |
|---|---|---|
| Cần duy nhất | `DataFakerHelper`, thêm hậu tố số | Họ nhân viên, Employee Id, username |
| Cố định | JSON trong `testData/`, đọc bằng `JsonHelper` vào model | Thông tin My Info |
| Nhiều bộ giá trị | Scenario Outline | Login_02: sai username, sai mật khẩu |
| Ngày nghỉ phép | `DateHelper` tính ngày làm việc kế tiếp | Leave_02, Leave_07 |

Model trong `models/` là Java record: `Employee`, `SystemUser`, `LeaveRequest`, `PersonalDetails`.

### 4.5 Chạy lại test fail và CI

Mỗi runner ghi scenario fail vào `target/rerun/<module>.txt`; `RerunFailedRunner` đọc các file này để chạy lại.

```mermaid
flowchart LR
    Push[Push vào master hoặc bấm chạy tay] --> Smoke[Chạy smoke, Chrome headless]
    Smoke -->|pass| Green[Job xanh]
    Smoke -->|fail| Rerun[Chạy lại test fail]
    Rerun -->|pass| Flaky[Job xanh, cảnh báo test chập chờn]
    Rerun -->|fail| Red[Job đỏ]
```

GitHub Actions lưu `allure-results` 7 ngày trong mọi trường hợp. Push chỉ sửa file `.md` thì không chạy.

## 5. Kết quả PoC

Lần chạy đủ gần nhất: 28/12/2026, headless.

| Trình duyệt | Kết quả |
|---|---|
| Chrome | 31/31 pass |
| Firefox | 31/31 pass |
| Edge | 31/31 pass |

Chạy tuần tự cả suite mất khoảng 12 đến 17 phút tùy trình duyệt. Smoke trên GitHub Actions mất khoảng 7 đến 9 phút.

### Thiết kế đã thay đổi sau PoC

| Vấn đề gặp phải | Thay đổi |
|---|---|
| Assert dừng ở lỗi đầu tiên, phải chạy nhiều lần mới thấy hết lỗi | Chuyển sang soft assert cho cả scenario, `assertAll()` trong hook |
| Chờ link vừa bấm biến mất: link trong menu con mất ngay khi menu đóng, test gõ vào trang cũ | Chờ thẻ `html` của trang cũ bị thay |
| Chờ loading biến mất nhưng loading chưa kịp hiện | Chờ thêm dấu hiệu trang đã sẵn sàng: URL, một ô hiện ra hoặc ô đã có giá trị |
| Lệnh kill driver toàn máy có thể tắt nhầm driver của project khác | Bỏ, chỉ dùng `driver.quit()` |
| Đăng nhập hỏng nhưng lỗi báo ở bước sau, khó tìm nguyên nhân | Bước đăng nhập chờ Dashboard, fail đúng chỗ |
| Kiểm lỗi "Required" không phân biệt ô nào, test có thể pass sai | Đọc lỗi theo từng ô |
| Họ ngẫu nhiên có dấu nháy (O'Keefe) làm hỏng XPath | Chỉ giữ chữ cái khi sinh tên |
| Chạy ngày 31/12, ngày nghỉ rơi sang kỳ phép năm sau | Cấp phép cho cả hai kỳ khi cần |
| Test chạy lại pass thì CI xanh, dễ bỏ sót test chập chờn | CI ghi danh sách test chập chờn vào trang tóm tắt |

## 6. Giới hạn và rủi ro

- Site demo dùng chung, dữ liệu có thể bị người khác xóa hoặc site reset giữa chừng làm test fail. Cách xử lý hiện tại là chạy lại test fail.
- Suite chạy tuần tự. `DriverFactory` đã dùng `ThreadLocal`, nhưng Employee Id và username sinh theo mili giây nên cần thêm phần phân biệt luồng trước khi bật song song.
- CI chỉ chạy nhóm smoke trên Chrome. Firefox và Edge đang chạy ở máy cá nhân.
- Danh sách ngày lễ (`leave.holidays`) lấy từ site ngày 17/12/2026, site đổi thì phải cập nhật.
- Giá trị chứa dấu `'` làm hỏng các locator XPath dùng nháy đơn, cần viết locator riêng.
- `clickToButtonByText` bấm nút đầu tiên khớp chữ; trang có nhiều nút trùng tên cần locator riêng.

## 7. Mở rộng

**Thêm module:**

1. Viết feature, gắn tag module và tag test case.
2. Tạo Page Object kế thừa `BasePage`; chỉ tạo PageUI khi hàm component có sẵn không đủ.
3. Viết step definitions, dùng lại `CommonSteps` khi có thể.
4. Tạo runner, thêm vào `testng.xml` và thêm file rerun vào `RerunFailedRunner`.
5. Chạy trên cả ba trình duyệt.

**Áp dụng cho web app khác:**

- Giữ nguyên: các tầng, `PageGenerator`, `DriverFactory`, `ConfigReader`, context, phần bọc Selenium trong `BasePage`.
- Viết lại: `BasePageUI` và các hàm component, hàm chờ loading, chuyển trang (phụ thuộc giao diện OrangeHRM).
- Thay mới: page object, feature, model, hook dọn dữ liệu, cấu hình url và tài khoản.
