# Hướng dẫn sử dụng: OrangeHRM Automation Framework

Cập nhật 30/12/2026. Lý do thiết kế và quy tắc từng tầng: xem [tài liệu thiết kế](thiet-ke-framework.md).

1. [Cài đặt](#1-cài-đặt)
2. [Cấu hình](#2-cấu-hình)
3. [Chạy test](#3-chạy-test)
4. [Đọc báo cáo](#4-đọc-báo-cáo)
5. [Viết test mới](#5-viết-test-mới)
6. [Lỗi thường gặp](#6-lỗi-thường-gặp)

## 1. Cài đặt

| Cần có | Kiểm tra | Ghi chú |
|---|---|---|
| JDK 25 | `java -version` | |
| Maven 3.8 trở lên | `mvn -v` | Dòng "Java version" phải là 25 |
| Chrome, Firefox hoặc Edge | | Không cần tải driver, Selenium Manager tự tải |
| Allure CLI | `allure --version` | Chỉ cần khi mở báo cáo |
| IntelliJ IDEA | | Không bắt buộc |

```bash
git clone https://github.com/Jasmine1812/orangehrm-automation.git
cd orangehrm-automation

# Biên dịch cả code chính và code test (lần đầu Maven tải thư viện nên lâu hơn)
mvn clean test-compile

# Chạy thử một test để chắc máy đã sẵn sàng
mvn clean test -Dcucumber.filter.tags="@Login_01"
```

Thấy `Tests run: 1, Failures: 0` và `BUILD SUCCESS` là cài đặt xong. Site test là site demo công khai nên máy cần có mạng.

## 2. Cấu hình

File `src/main/resources/config.properties`:

| Key | Ý nghĩa | Giá trị hiện tại |
|---|---|---|
| `url` | Site cần test | Site demo OrangeHRM |
| `browser` | `chrome`, `firefox` hoặc `edge` | `chrome` |
| `headless` | `true`: chạy ẩn trình duyệt | `false` |
| `firefox.binary` | Đường dẫn file chạy của Firefox | Đường dẫn Firefox snap trên Ubuntu |
| `admin.username`, `admin.password` | Tài khoản Admin | Tài khoản công khai của site demo |
| `timeout.short`, `timeout.long` | Thời gian chờ tối đa (giây) | `5`, `15` |
| `date.format` | Định dạng ngày của site | `yyyy-dd-MM` |
| `leave.holidays` | Ngày lễ của site, dạng `MM-dd` | Danh sách lấy ngày 17/12/2026 |

Muốn đổi cho một lần chạy thì thêm `-Dkey=value`, không cần sửa file:

```bash
mvn clean test -Dbrowser=edge -Dheadless=true -Dtimeout.long=30
```

**Firefox:** nếu không cài bằng snap (Windows, macOS, bản cài thường trên Linux) thì để trống `firefox.binary`.

## 3. Chạy test

### Các lệnh thường dùng

| Việc cần làm | Lệnh |
|---|---|
| Cả suite (12 đến 17 phút) | `mvn clean test` |
| Nhóm smoke | `mvn clean test -Dcucumber.filter.tags="@smoke"` |
| Một module | `mvn clean test -Dcucumber.filter.tags="@PIM"` |
| Một test case | `mvn clean test -Dcucumber.filter.tags="@Leave_06"` |
| Kết hợp tag | `mvn clean test -Dcucumber.filter.tags="@PIM and not @smoke"` |
| Đổi trình duyệt, chạy ẩn | `mvn clean test -Dbrowser=firefox -Dheadless=true` |

Trong IntelliJ: mở class trong `src/test/java/runners`, bấm nút Run cạnh tên class để chạy một module.

### Chạy lại test fail

```bash
mvn test -Dtest=RerunFailedRunner
```

- Không thêm `clean`: lệnh này đọc danh sách test fail trong `target/rerun/`, `clean` sẽ xóa mất.
- Lần chạy đầu có `-Dbrowser` hay `-Dheadless` thì phải ghi lại, ví dụ `mvn test -Dtest=RerunFailedRunner -Dbrowser=firefox -Dheadless=true`.
- Chạy lại mà pass thì có thể do site chậm hoặc bị reset, nhưng vẫn nên xem ảnh và lỗi của lần fail đầu.

### GitHub Actions

Workflow "Smoke test" chạy nhóm `@smoke` trên Chrome headless khi push vào `master` (trừ khi chỉ sửa file `.md`).
Chạy tay: tab **Actions** → **Smoke test** → **Run workflow**.

| Kết quả | Ý nghĩa |
|---|---|
| Xanh, không cảnh báo | Pass ngay lần đầu |
| Xanh, có cảnh báo "Có test chập chờn" | Có test fail lần đầu, chạy lại thì pass; danh sách nằm ở trang tóm tắt |
| Đỏ | Chạy lại vẫn fail, hoặc lỗi trước khi chạy được test |

Muốn xem báo cáo của lần chạy trên GitHub: tải `allure-results` ở cuối trang tóm tắt (giữ 7 ngày), giải nén rồi chạy
`allure serve <thư mục vừa giải nén>`.

## 4. Đọc báo cáo

```bash
allure serve target/allure-results
```

Lệnh này tạo báo cáo và mở trên trình duyệt; bấm `Ctrl+C` trong terminal để tắt.

Khi có test fail, xem theo thứ tự:

1. **Thông báo lỗi** ở đầu trang của test:
   - `The following asserts failed`: kết quả sai so với mong đợi. Mỗi lỗi có nhãn `[Module] - tên trường`, giá trị mong đợi
     (`expected`) và giá trị thực tế (`found`). Một lần chạy liệt kê hết các điểm sai.
   - `TimeoutException`: chờ quá lâu mà không thấy element. Đọc locator trong lỗi để biết đang chờ gì.
2. **Bước bị fail** trong danh sách step. Lỗi so sánh kết quả được báo ở hook `verifyAllSoftAssertions` cuối scenario,
   nên các bước Then vẫn hiện xanh.
3. **Ảnh chụp** ở phần Tear down. Đây là màn hình cuối scenario, không phải lúc nào cũng là màn hình lúc sai.
4. **Tab Retries**: kết quả các lần chạy trước, nếu đã dùng `RerunFailedRunner`.
5. **Dòng `CẢNH BÁO: không xóa được nhân viên ...`** (nếu có): test không bị ảnh hưởng nhưng site còn dữ liệu thừa.

| File khác | Nội dung |
|---|---|
| `logs/orangehrm.log` | Log lần chạy gần nhất, bị ghi đè ở lần chạy sau |
| `target/cucumber/<module>.html` | Báo cáo Cucumber, mở thẳng bằng trình duyệt |
| `target/rerun/<module>.txt` | Danh sách scenario fail, rỗng nếu pass hết |

`mvn clean` xóa cả thư mục `target`, gồm kết quả Allure. Cần giữ thì chép `target/allure-results` ra chỗ khác trước.

## 5. Viết test mới

Ví dụ dưới đây thêm module **Directory** với một test: tạo nhân viên rồi tìm nhân viên đó trong trang Directory.
Module này chưa có trong project; code đã chạy pass trên Chrome, Firefox và Edge ngày 30/12/2026.

Chỉ thêm test vào module có sẵn thì làm bước 1 đến 4 trong các file của module đó, bỏ qua bước 5.

### Bước 1: Viết feature

`src/test/resources/features/directory/directory.feature`

```gherkin
@Directory
Feature: Directory - Search employees

  Background:
    Given The user is on the login page
    And The user logs in with the admin account

  @Directory_01 @regression @cleanupEmployee
  Scenario: Search an employee by name in the directory
    Given A new employee has been added
    When The user searches the directory for the employee
    Then The search result should be "(1) Record Found"
    And The directory should show the employee name
```

- Tag module ở đầu file, tag test case và nhóm (`@smoke` hoặc `@regression`) ở từng scenario.
- `@cleanupEmployee`: bắt buộc khi test có tạo nhân viên, để hook xóa sau khi chạy.
- Tìm step có sẵn trong `stepDefinitions/` trước khi viết câu mới. Ở đây chỉ có 2 câu mới: tìm trong Directory và kiểm tên.

### Bước 2: Khai báo locator (nếu cần)

Kiểm tra hàm có sẵn trong `BasePage` trước, chỉ khai báo locator khi không có hàm phù hợp:

| Cần thao tác | Hàm có sẵn |
|---|---|
| Mở menu trái, tab trên cùng | `openSidebarMenu`, `openTopbarMenu`, `openTopbarSubMenu` |
| Ô nhập, ô nhiều dòng | `inputToTextboxByLabel`, `inputToTextareaByLabel` |
| Dropdown, radio | `selectItemInDropdownByLabel`, `checkToRadioByLabel` |
| Ô có gợi ý | `selectItemInAutocompleteByLabel` |
| Nút | `clickToButtonByText` |
| Thông báo, lỗi dưới ô | `getSuccessToastMessage`, `getInfoToastMessage`, `getFieldErrorMessageByLabel` |
| Bảng kết quả | `isRecordsFoundTextDisplayed`, `getTableCellTextByColumnName` |

`src/main/java/pageUIs/directory/DirectoryPageUI.java`

```java
package pageUIs.directory;

public final class DirectoryPageUI {
    // Tên nhân viên trên thẻ kết quả
    public static final String EMPLOYEE_CARD_NAME = "css=.orangehrm-directory-card-header";

    private DirectoryPageUI() {
    }
}
```

### Bước 3: Viết page object

`src/main/java/pageObjects/directory/DirectoryPageObject.java`

```java
package pageObjects.directory;

import commons.BasePage;
import commons.BasePageUI;
import models.Employee;
import org.openqa.selenium.WebDriver;
import pageUIs.directory.DirectoryPageUI;

public class DirectoryPageObject extends BasePage {
    // Phải là public và nhận WebDriver thì PageGenerator mới tạo được page
    public DirectoryPageObject(WebDriver driver) {
        super(driver);
    }

    public void searchEmployeeByName(Employee employee) {
        // Ô gợi ý của trang này không tìm được theo họ tên đầy đủ nên chỉ gõ họ, rồi chọn đúng tên trong gợi ý
        inputToTextboxByLabel("Employee Name", employee.lastName());
        clickToElement(BasePageUI.AUTOCOMPLETE_OPTION_BY_TEXT, employee.fullName());
        clickToButtonByText("Search");
    }

    public String getEmployeeCardName() {
        return getElementText(DirectoryPageUI.EMPLOYEE_CARD_NAME);
    }
}
```

- Kế thừa `BasePage`, constructor `public` nhận `WebDriver`.
- Không assert ở đây; hàm chỉ thao tác hoặc trả về giá trị.
- Trang tải dữ liệu chậm thì chờ dấu hiệu trang đã sẵn sàng (URL, ô đã có giá trị), không dùng `Thread.sleep`.

### Bước 4: Viết step definitions

`src/test/java/stepDefinitions/directory/DirectorySteps.java`

```java
package stepDefinitions.directory;

import commons.PageGenerator;
import context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.Employee;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.directory.DirectoryPageObject;

public class DirectorySteps {
    private final TestContext context;
    private DirectoryPageObject directoryPage;

    // PicoContainer truyền vào cùng TestContext với Hooks và các class Steps khác
    public DirectorySteps(TestContext context) {
        this.context = context;
    }

    private SoftAssert verify() {
        return context.getScenarioContext().getSoftAssert();
    }

    @When("The user searches the directory for the employee")
    public void theUserSearchesTheDirectoryForTheEmployee() {
        // Nhân viên do bước "A new employee has been added" (PimSteps) tạo và lưu
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        DashboardPageObject currentPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
        directoryPage = currentPage.openSidebarMenu("Directory", DirectoryPageObject.class);
        directoryPage.searchEmployeeByName(employee);
    }

    @Then("The directory should show the employee name")
    public void theDirectoryShouldShowTheEmployeeName() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        verify().assertEquals(directoryPage.getEmployeeCardName(), employee.fullName(), "[Directory] - employee name");
    }
}
```

- Dữ liệu dùng qua nhiều bước thì lưu và lấy bằng `ScenarioContext` (`set`, `get`).
- Dùng `verify()`, không dùng `Assert` của TestNG và không gọi `assertAll()`: hook đã gọi một lần ở cuối scenario.
- Mỗi lần verify phải có nhãn `[Module] - tên trường` để đọc được lỗi trong báo cáo.

### Bước 5: Tạo runner và đăng ký module

`src/test/java/runners/DirectoryRunner.java`

```java
package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features/directory",
        glue = "stepDefinitions",
        tags = "@Directory",
        plugin = {
                "pretty",
                "html:target/cucumber/directory.html",
                "rerun:target/rerun/directory.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        }
)
public class DirectoryRunner extends AbstractTestNGCucumberTests {
}
```

Thêm vào `testng.xml`, trước thẻ `</suite>`:

```xml
<test name="Directory">
    <classes>
        <class name="runners.DirectoryRunner"/>
    </classes>
</test>
```

Thêm file rerun vào `features` của `RerunFailedRunner`. Quên bước này thì test fail của module mới không được chạy lại:

```java
features = {"@target/rerun/login.txt", "@target/rerun/pim.txt", "@target/rerun/admin.txt",
        "@target/rerun/leave.txt", "@target/rerun/myInfo.txt", "@target/rerun/directory.txt"},
```

### Bước 6: Chạy và kiểm tra

```bash
mvn clean test -Dcucumber.filter.tags="@Directory"
mvn clean test -Dcucumber.filter.tags="@Directory" -Dbrowser=firefox
mvn clean test -Dcucumber.filter.tags="@Directory" -Dbrowser=edge
```

Trước khi commit:

- [ ] Pass trên các trình duyệt cần hỗ trợ.
- [ ] Sửa tạm giá trị mong đợi cho sai: test phải fail. Xong thì sửa lại.
- [ ] Log có dòng `Đã xóa nhân viên ...` nếu test có tạo nhân viên.
- [ ] Commit theo dạng `OrangeHRM - <chức năng> - <test case hoặc mô tả>`.

## 6. Lỗi thường gặp

| Hiện tượng | Nguyên nhân và cách xử lý |
|---|---|
| `Trình duyệt không hỗ trợ: ...` | Giá trị `browser` sai, chỉ dùng `chrome`, `firefox`, `edge` |
| Firefox không mở được | Kiểm tra `firefox.binary`: Firefox snap phải trỏ đúng file, cài thường thì để trống |
| Test upload lỗi trên Firefox snap | Firefox snap không đọc được `/tmp`, để file trong `src/test/resources/uploadFiles` |
| `Tests run: 0` nhưng vẫn `BUILD SUCCESS` | Tag gõ sai, hoặc `RerunFailedRunner` không có test fail nào để chạy lại. Luôn nhìn số test đã chạy, không chỉ nhìn `BUILD SUCCESS` |
| `UndefinedStepException` | Câu trong feature không khớp câu nào trong step definitions |
| `Không tạo được page ...` | Page object thiếu constructor `public` nhận `WebDriver` |
| `ScenarioContext chưa có dữ liệu: ...` | Thiếu bước Given tạo dữ liệu, ví dụ `A new employee has been added` |
| `InvalidSelectorException` | Giá trị truyền vào có dấu `'` làm hỏng XPath, cần viết locator riêng |
| Ô gợi ý báo "No Records Found" dù nhân viên đã có | Thử gõ họ thay vì họ tên đầy đủ, như trang Directory ở mục 5 |
| Bấm nhầm nút khi trang có 2 nút cùng tên | `clickToButtonByText` bấm nút đầu tiên, cần viết locator riêng |
| Đăng nhập bằng nhân viên vừa tạo báo sai tài khoản | Site demo có thể vừa reset hoặc dữ liệu bị người khác xóa, chạy lại test |
