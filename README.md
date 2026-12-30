# OrangeHRM Automation Framework

Framework kiểm thử tự động giao diện web cho [OrangeHRM](https://opensource-demo.orangehrmlive.com),
viết bằng **Java + Selenium + Cucumber (BDD)**, chạy bằng **TestNG**, báo cáo bằng **Allure**.

- 30 test case (31 lượt chạy), 5 module: Login, PIM, Admin (User Management), Leave, My Info
- Page Object Model tách locator (PageUI) khỏi thao tác (PageObject)
- Mỗi test tự tạo dữ liệu riêng (DataFaker) và tự dọn sau khi chạy, nên chạy được trên site demo dùng chung
- Chụp ảnh khi fail, chạy lại test fail, log bằng Log4j2
- Chạy trên Chrome, Firefox và Edge, có chế độ headless

Tài liệu:

- [Hướng dẫn sử dụng](docs/huong-dan-su-dung.md): cài đặt, cấu hình, chạy test, đọc báo cáo, viết test mới
- [Tài liệu thiết kế](docs/thiet-ke-framework.md): kiến trúc, quyết định thiết kế, kết quả PoC
- [Báo cáo tổng kết](docs/bao-cao-tong-ket.md): kết quả PoC, bài học, đề xuất lộ trình áp dụng

## Công nghệ

| Thành phần       | Phiên bản |
|------------------|-----------|
| Java             | 25        |
| Selenium         | 4.54.0 (Selenium Manager tự tải driver) |
| Cucumber         | 7.34.9 (picocontainer để chia sẻ context) |
| TestNG           | 7.12.0    |
| Allure           | 2.35.6    |
| Log4j2           | 2.26.1    |
| DataFaker        | 2.7.0     |
| Jackson          | 2.23.0    |
| Maven Surefire   | 3.5.6     |

## Cấu trúc thư mục

```
src/main/java
├── config/          ConfigReader: đọc config.properties, ưu tiên tham số -D
├── driver/          BrowserList, DriverFactory (ThreadLocal, headless, đóng driver)
├── commons/         BasePage (bọc Selenium + hàm component), BasePageUI, PageGenerator, GlobalConstants
├── pageObjects/     Thao tác theo từng trang, chia theo module
├── pageUIs/         Locator của từng trang (chỉ hằng String)
├── models/          Employee, SystemUser, LeaveRequest, PersonalDetails (record)
└── utilities/       DataFakerHelper, DateHelper, JsonHelper
src/main/resources   config.properties, log4j2.xml

src/test/java
├── context/         TestContext (driver + ScenarioContext), ScenarioContext (dữ liệu + SoftAssert)
├── runners/         Mỗi module một runner + RerunFailedRunner
└── stepDefinitions/ Steps theo module, CommonSteps, Hooks
src/test/resources
├── features/        File .feature theo module
├── testData/        Dữ liệu cố định dạng JSON
└── uploadFiles/     File dùng cho test upload
```

## Kiến trúc

Các tầng gọi từ trên xuống, không gọi ngược:

```
testng.xml → Runner → Feature → Step definitions → Page Object → BasePage → DriverFactory
                                  │                     │             │
                            assert ở đây             PageUI       BasePageUI
                            ScenarioContext
```

- **Feature** viết theo nghiệp vụ (Given/When/Then), không nhắc locator.
- **Step definitions** gọi page object và là nơi duy nhất verify kết quả.
- **Page object** không assert; hàm chuyển trang trả về page mới.
- **Verify**: mọi bước Then ghi vào `SoftAssert` của scenario, `Hooks` gọi `assertAll()` một lần ở cuối,
  nên một lần chạy thấy hết các điểm sai.
- **Hooks** (`@After`, order lớn chạy trước): `assertAll` (3) → chụp ảnh khi fail (2) → dọn dữ liệu theo tag `@cleanupEmployee` (1) → đóng browser (0).
- Không dùng `Thread.sleep` hay implicit wait; chỉ explicit wait với timeout lấy từ config.

## Yêu cầu

- JDK 25, Maven 3.8+
- Chrome, Firefox hoặc Edge (driver do Selenium Manager tự tải)
- Allure CLI nếu muốn mở report (`allure --version`)

## Cấu hình

`src/main/resources/config.properties`:

| Key                    | Ý nghĩa                                   | Mặc định |
|------------------------|-------------------------------------------|----------|
| `url`                  | Site cần test                              | site demo OrangeHRM |
| `browser`              | `chrome`, `firefox`, `edge`                | `chrome` |
| `headless`             | Chạy ẩn trình duyệt                        | `false`  |
| `firefox.binary`       | Đường dẫn Firefox (cần khi cài bằng snap trên Ubuntu; để trống nếu không cần) | |
| `admin.username/password` | Tài khoản Admin của site demo (public) | `Admin` / `admin123` |
| `timeout.short/long`   | Thời gian chờ (giây)                       | `5` / `15` |
| `date.format`          | Định dạng ngày của site                    | `yyyy-dd-MM` |
| `leave.holidays`       | Ngày lễ của site (MM-dd), bỏ qua khi chọn ngày nghỉ | |

Mọi key đều ghi đè được bằng `-D`, không cần sửa file, ví dụ `-Dbrowser=firefox -Dheadless=true`.

## Cách chạy

```bash
# Cả suite (5 module, theo testng.xml)
mvn clean test

# Chạy ẩn trên Firefox
mvn clean test -Dbrowser=firefox -Dheadless=true

# Theo tag: một module, một test case, hoặc nhóm smoke/regression
mvn clean test -Dcucumber.filter.tags="@PIM"
mvn clean test -Dcucumber.filter.tags="@Leave_06"
mvn clean test -Dcucumber.filter.tags="@smoke"

# Chạy lại các test vừa fail (không dùng clean để giữ file rerun và kết quả Allure)
mvn test -Dtest=RerunFailedRunner
```

Tag dùng trong feature:

| Tag                         | Ý nghĩa |
|-----------------------------|---------|
| `@Login`, `@PIM`, `@Admin`, `@Leave`, `@MyInfo` | Module |
| `@PIM_01`, `@Admin_05`...   | Test case (khớp mã trong bảng test case) |
| `@smoke`, `@regression`     | Nhóm chạy |
| `@cleanupEmployee`          | Xóa nhân viên do test tạo sau khi chạy |

## Báo cáo và log

```bash
# Mở Allure report từ kết quả vừa chạy
allure serve target/allure-results
```

- Allure: kết quả từng step, ảnh chụp khi fail, lần chạy lại nằm trong tab Retries.
- Cucumber HTML: `target/cucumber/<module>.html`
- Danh sách test fail: `target/rerun/<module>.txt`
- Log: console và `logs/orangehrm.log`

## Dữ liệu test

- Dữ liệu cần duy nhất (tên nhân viên, Employee Id, username) sinh bằng DataFaker, thêm hậu tố số để không trùng.
- Dữ liệu cố định (thông tin My Info) để trong `testData/*.json`, đọc bằng Jackson vào model.
- Site demo dùng chung và có thể bị reset: test không dựa vào dữ liệu có sẵn (trừ tài khoản Admin),
  tự tạo dữ liệu ở bước Given và xóa trong `@After`.

## Giới hạn đã biết

- Site demo dùng chung: thỉnh thoảng dữ liệu do test tạo bị người khác xóa hoặc site reset giữa chừng, khiến test fail
  không do lỗi code. Chạy lại bằng `RerunFailedRunner`.
- Chạy tuần tự (khoảng 14 phút trên Chrome headless). `DriverFactory` dùng `ThreadLocal` nên có thể bật chạy song song,
  nhưng không nên chạy song song nặng lên site demo.
