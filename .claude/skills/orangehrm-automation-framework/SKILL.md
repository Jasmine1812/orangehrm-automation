---
name: "orangehrm-automation-framework"
description: "Dùng khi xây, mở rộng hoặc review framework automation test OrangeHRM (Java + Selenium + Cucumber) của người dùng, hoặc áp dụng framework này cho web app khác: các tầng, quy tắc, cấu trúc thư mục, thứ tự dựng."
---

# Framework automation OrangeHRM: Java + Selenium + Cucumber

Framework do người dùng tự dựng, ghép từ ba nguồn: khóa học automation của thầy (Page Object, BasePage, PageUI, Factory
pattern, Component Pattern, checklist review code), dự án fptplayautotest ở công ty (Cucumber BDD, TestContext, runner
theo module, chạy lại test fail) và các repo GitHub của người dùng. Dự án đầu tiên: OrangeHRM, chỉ test trên site demo
chính thức https://opensource-demo.orangehrmlive.com (tài khoản Admin / admin123).

## Cách làm việc với người dùng

- Người dùng muốn **tự gõ code từng bước để nhớ lâu**. Mặc định: nói rõ việc cần làm, tên class/hàm, lý do; **hiển thị
  code trọn file hoặc cả khung trong câu trả lời để người dùng nhìn và tự gõ**. Không tự tạo hay sửa file code trong
  project, trừ khi người dùng yêu cầu rõ ("gõ giúp", "sửa giúp").
- Trước khi hướng dẫn, xác định đang ở bước nào trong "Thứ tự dựng framework": đọc code nếu có (repo, file đính kèm);
  nếu không có thì hỏi một câu.
- Trả lời bằng tiếng Việt. Môi trường của người dùng: Ubuntu, JDK 25, IntelliJ IDEA, Maven.
- Nếu đang ở Project "Automation Test" trên claude.ai, đọc thêm: `claude/orangehrm-automation-so-do.md` (sơ đồ đã chốt),
  `claude/orangehrm-so-sanh-tai-lieu-thay.md` (so với tài liệu thầy và FPT Play), `claude/fptplayautotest-cau-truc.md`.
- Chỉ đổi một quyết định bên dưới khi người dùng nói đổi; khi đổi, nhắc cập nhật doc sơ đồ và skill này.
- Với web app khác: giữ nguyên các tầng và quy tắc, chỉ đổi tên project, module, url, tài khoản.

## Quyết định đã chốt

| Chủ đề          | Lựa chọn                                                                                                                          |
|-----------------|-----------------------------------------------------------------------------------------------------------------------------------|
| Tầng test       | Cucumber BDD chạy bằng TestNG (`AbstractTestNGCucumberTests`), PicoContainer                                                      |
| Page            | Page Object + PageUI riêng; Page Object không assert                                                                              |
| Element         | Component Pattern ngay từ đầu: hàm động theo label/name trong BasePage + BasePageUI                                               |
| Khởi tạo page   | `PageGenerator.getPage(Class<T> pageClass, WebDriver driver)` dùng Generic + Reflection; mọi page có constructor nhận `WebDriver` |
| Driver          | `DriverFactory` + enum `BrowserList`, `ThreadLocal<WebDriver>`, Selenium Manager (không dùng WebDriverManager)                    |
| Browser         | Chrome, Firefox, Edge + chế độ headless                                                                                           |
| Cấu hình        | Java Properties thuần: `config.properties` chứa giá trị thật, `ConfigReader` ưu tiên `-D` hơn file                                |
| Hằng cố định    | `GlobalConstants`: đường dẫn thư mục, timeout mặc định (không để url, mật khẩu)                                                   |
| Report          | Allure (`allure-cucumber7-jvm`) + log4j2                                                                                          |
| Chạy            | Tuần tự, nhưng thiết kế sẵn để bật song song                                                                                      |
| Verify          | Soft assert cả scenario, `assertAll()` một lần trong `@After` (giai đoạn 2)                                                       |
| Test data       | DataFaker cho dữ liệu cần duy nhất, JSON cho dữ liệu cố định; test tự tạo, tự dọn                                                 |
| Module đầu tiên | Login, PIM, Admin (User Management), Leave, My Info                                                                               |

## Các tầng và quy tắc

Gọi từ trên xuống; không gọi ngược, không nhảy tầng.

1. **Runner** (`runners/`): mỗi module một class, khai báo features, glue, tags, plugin (Allure,
   `rerun:target/rerun/[module].txt`). `RerunFailedRunner` đọc `@target/rerun/...`. Muốn chạy song song: override
   `scenarios()` với `@DataProvider(parallel = true)`.
2. **Feature** (`features/[module]/`): Given/When/Then tương ứng Arrange/Act/Assert. Tag module (`@PIM`), tag test case
   (`@PIM_01`), tag dọn dữ liệu (ví dụ `@cleanupEmployee`). Câu viết theo nghiệp vụ, không nhắc locator hay thao tác kỹ
   thuật.
3. **Step definitions** (`stepDefinitions/[module]/`): nhận `TestContext` qua constructor; gọi page object;
   **assert/verify chỉ nằm ở đây**. Không gọi Selenium API, không if/else hay vòng lặp nghiệp vụ, không hard-code text
   kỳ vọng (lấy từ test data).
4. **Page objects** (`pageObjects/[module]/`): kế thừa BasePage, constructor nhận WebDriver và gọi `super(driver)`. Tên
   hàm theo bước thủ công (`clickToSaveButton`, `inputToFirstNameTextbox`). Hàm trả boolean bắt đầu bằng `is` và chỉ trả
   giá trị. Hàm chuyển trang trả về page mới qua `PageGenerator`. Không assert. Chỉ dùng PageUI của chính page đó hoặc
   BasePageUI. Chỉ viết hàm mà test đang cần.
5. **Page UI** (`pageUIs/[module]/`): chỉ chứa `public static final String`; tên viết hoa dạng TÊN_LOẠI (`SAVE_BUTTON`,
   `FIRST_NAME_TEXTBOX`); giá trị có tiền tố `css=`, `xpath=`, `id=`, `name=`, `class=`. Ưu tiên CSS; dùng XPath khi cần
   lọc theo text hoặc đi theo quan hệ cha/anh em. Locator động dùng `%s`. Không nhét dữ liệu test (text kết quả) vào
   locator.
6. **BasePage + BasePageUI** (`commons/`):
    - `getByLocator`: tách tiền tố bằng `split("=", 2)` + switch, không phân biệt hoa thường; báo lỗi rõ khi tiền tố
      sai.
    - Hàm bọc Selenium (wait, click, sendKeys, getText, isDisplayed, dropdown...) nhận
      `String locator, String... params`, ghép bằng `String.format`.
    - Hàm component: textbox, dropdown, radio, checkbox theo label hoặc name.
    - Hàm mở menu/sidebar dùng chung, trả về page bằng `Class<T>`; hàm chờ loading.
    - Không `Thread.sleep`; dùng explicit wait với timeout lấy từ config.
7. **DriverFactory** (`driver/`): tạo driver theo `BrowserList.valueOf(name.toUpperCase())`, set headless/options, lưu
   vào `ThreadLocal` ngay sau khi tạo (trước maximize); hàm đóng gọi `quit()` rồi xóa khỏi `ThreadLocal`. Không kill
   process driver toàn máy (`pkill` kill nhầm driver của project khác hoặc fork chạy song song).

Dùng chung:

- **TestContext** (`context/`): giữ driver và `ScenarioContext`; PicoContainer tạo mới cho mỗi scenario.
- **ScenarioContext**: dữ liệu chia sẻ giữa các step trong một scenario + `SoftAssert`.
- **Hooks**: `@Before` mở browser và vào url; `@After` chụp ảnh khi `scenario.isFailed()` và attach vào report, dọn dữ
  liệu theo tag (lỗi dọn thì ghi log + `scenario.log`, không làm fail test), đóng driver.
- **ConfigReader** (`config/`): load `config.properties` một lần; `get(key)` trả
  `System.getProperty(key, props.getProperty(key))`; thêm hàm trả int/boolean.
- **Test data**: model trong `models/`, đọc JSON bằng Jackson, sinh dữ liệu bằng DataFaker.

## Cấu trúc thư mục

```
orangehrm-automation/
├── pom.xml
├── testng.xml
├── .gitignore               # bin, test-output, target, logs, allure-results
├── src/main/java/
│   ├── commons/             # BasePage, BasePageUI, GlobalConstants, PageGenerator
│   ├── driver/              # BrowserList, DriverFactory
│   ├── config/              # ConfigReader
│   ├── pageObjects/         # login/ dashboard/ pim/ admin/ leave/ myInfo/
│   ├── pageUIs/             # cùng cấu trúc pageObjects
│   ├── models/              # Employee, SystemUser, LeaveRequest
│   └── utilities/           # JsonHelper, DataFakerHelper
├── src/main/resources/      # config.properties, log4j2.xml
├── src/test/java/
│   ├── context/             # TestContext, ScenarioContext
│   ├── runners/             # LoginRunner, PimRunner, AdminRunner, LeaveRunner, MyInfoRunner, RerunFailedRunner
│   └── stepDefinitions/     # Hooks, commons/ và một package cho mỗi module
└── src/test/resources/      # features/[module]/, testData/, uploadFiles/, allure.properties
```

## Verify

- **Hiện tại (giai đoạn 2, từ 18/12/2026)**: mọi bước Then ghi vào `SoftAssert` của ScenarioContext qua hàm
  `private SoftAssert verify()` trong class Steps. Không dùng `org.testng.Assert`, không gọi `assertAll()` trong step.
- `Hooks.verifyAllSoftAssertions` (`@After(order = 3)`) gọi `assertAll()` một lần, chạy trước chụp ảnh (2), dọn dữ liệu
  (1), đóng browser (0). Ảnh khi fail là màn hình cuối scenario.
- Mỗi assert phải có message dạng "[Module] - [field]" vì lỗi chỉ được báo ở `@After`.
- Khi dựng framework mới cho web app khác: có thể bắt đầu bằng giai đoạn 1 (hard assert ở mỗi bước Then, bước kiểm nhiều
  field dùng `SoftAssert` + `assertAll()` cuối bước), xong các module đầu thì chuyển sang giai đoạn 2.

## Dữ liệu trên site demo

- Site demo dùng chung với mọi người, dữ liệu có thể bị sửa hoặc reset: không dựa vào dữ liệu có sẵn (trừ tài khoản
  Admin).
- Tự tạo dữ liệu có tên riêng (DataFaker + hậu tố thời gian), xóa sau scenario bằng hook theo tag.
- Không chạy song song nặng lên site demo.

## Thêm một chức năng hoặc module mới

1. Viết scenario trong feature, gắn tag.
2. Vẽ luồng các trang mà test case đi qua (làm cho 2–5 case đầu).
3. Tạo PageUI + Page Object kế thừa BasePage, chỉ những hàm test cần.
4. Dùng hàm component có sẵn trước khi viết hàm riêng.
5. Viết step definitions, nối dữ liệu từ test data.
6. Thêm runner và tag; chạy, sửa lỗi; chạy lại trên Chrome, Firefox, Edge.
7. Commit theo dạng `OrangeHRM - [chức năng] - [test case]`.

## Thứ tự dựng framework

1. `pom.xml`: dependency, compiler, surefire chạy `testng.xml`.
2. `config.properties` + `ConfigReader`.
3. `BrowserList` + `DriverFactory`.
4. `BasePage`: `getByLocator` và các hàm bọc Selenium.
5. Login chạy trọn luồng: LoginPageUI, LoginPageObject, login.feature, LoginSteps, LoginRunner, Hooks, TestContext,
   ScenarioContext, PageGenerator.
6. Allure + log4j2, chụp ảnh khi fail, chạy lại test fail.
7. BasePageUI + hàm component + menu/sidebar.
8. PIM → Admin (User Management) → Leave → My Info.
9. Chuyển verify sang giai đoạn 2; bật chạy song song khi cần.

## Checklist review code

- Chạy được trên Chrome, Firefox, Edge (Linux).
- Không còn import, biến, thư viện thừa; code đã format; đặt tên đúng convention Java (camelCase cho hàm/biến,
  PascalCase cho class, package chữ thường).
- Đúng quy tắc tầng ở trên: không assert trong page object, không Selenium API trong step, page object chỉ dùng PageUI
  của nó hoặc BasePageUI.
- Không hard-code dữ liệu test trong step và trong PageUI.
- Đủ điểm verify sau khi tạo/sửa/xóa (dữ liệu hiển thị khớp dữ liệu đã nhập); không có bước verify sai nghiệp vụ.
- Có dọn dữ liệu và đóng driver kể cả khi test fail.
- Không `Thread.sleep`; locator ngắn, ổn định.
- `.gitignore` đủ thư mục build/report/log; không commit key, token, mật khẩu thật.
- Commit message đúng format.

## Không mang sang từ FPT Play

fptplayautotest là dự án Appium trên box Android TV. Không đưa vào framework web: Appium server, adb,
`deviceConfig.json`, di chuyển focus bằng phím DPAD, lớp `elements/` (BaseElement, Button...), gọi API lấy dữ liệu mong
đợi (`fetchData`), thư mục `lang/`, `account.csv` theo thiết bị, cấu hình qua Maven filtering.