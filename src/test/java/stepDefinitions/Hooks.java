package stepDefinitions;

import commons.PageGenerator;
import config.ConfigReader;
import context.TestContext;
import driver.DriverFactory;
// Chọn đúng của io.cucumber.java, không chọn của TestNG hay JUnit
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import models.Employee;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.login.LoginPageObject;
import pageObjects.pim.EmployeeListPageObject;

public class Hooks {
    // Logger của Hooks: ghi log bắt đầu/kết thúc từng scenario
    private static final Logger log = LogManager.getLogger(Hooks.class);
    private final TestContext context;

    // PicoContainer truyền vào cùng TestContext với các class Steps
    public Hooks(TestContext context) {
        this.context = context;
    }

    // Chạy trước mỗi scenario; Cucumber tự truyền Scenario để lấy tên, tag
    @Before
    public void openBrowser(Scenario scenario) {
        log.info("===== BẮT ĐẦU: {} {}", scenario.getName(), scenario.getSourceTagNames());
        context.setDriver(DriverFactory.initDriver());
        context.getDriver().get(ConfigReader.get("url"));
    }

    // Giai đoạn 2: các bước Then chỉ ghi lỗi vào SoftAssert; báo tất cả lỗi verify một lần ở đây
    // order = 3 chạy trước chụp ảnh (2): assertAll ném lỗi thì scenario thành failed nên vẫn có ảnh (ảnh màn hình cuối scenario)
    // Các hook sau (dọn dữ liệu, đóng browser) vẫn chạy dù hook này ném lỗi
    @After(order = 3)
    public void verifyAllSoftAssertions() {
        context.getScenarioContext().getSoftAssert().assertAll();
    }

    // Với @After, order lớn chạy TRƯỚC: chụp ảnh (2) khi browser còn mở, rồi mới đóng (0)
    @After(order = 2)
    public void takeScreenshotIfFailed(Scenario scenario) {
        // Driver null khi @Before lỗi lúc mở browser: không có gì để chụp
        if (!scenario.isFailed() || context.getDriver() == null) {
            return;
        }
        try {
            // Ép kiểu sang TakesScreenshot, lấy ảnh dạng mảng byte (không cần lưu file)
            byte[] screenshot = ((TakesScreenshot) context.getDriver()).getScreenshotAs(OutputType.BYTES);
            // Gắn ảnh vào scenario; plugin Allure tự chuyển thành attachment trong report
            scenario.attach(screenshot, "image/png", scenario.getName());
            log.error("Scenario FAIL, đã chụp ảnh: {}", scenario.getName());
        } catch (Exception e) {
            // Browser đã crash thì không chụp được; ghi log, không che mất lỗi gốc của test
            log.warn("Không chụp được ảnh: {}", e.getMessage());
        }
    }

    // Chỉ chạy cho scenario có tag @cleanupEmployee
    @After(value = "@cleanupEmployee", order = 1)
    public void deleteEmployee(Scenario scenario) {
        // Scenario fail trước khi sinh dữ liệu thì không có gì để xóa
        if (!context.getScenarioContext().contains("employee")) {
            return;
        }
        String employeeId = context.getScenarioContext().get("employee", Employee.class).employeeId();
        try {
            LoginPageObject loginPage = PageGenerator.getPage(LoginPageObject.class, context.getDriver());
            // Test có thể dừng khi đang đăng nhập user khác (PIM_03): đăng xuất rồi đăng nhập lại bằng Admin
            loginPage.openPageUrl(ConfigReader.get("url") + "/web/index.php/auth/logout");
            DashboardPageObject dashboardPage = loginPage.loginToSystem(
                    ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
            // Không chờ Dashboard: đăng nhập lại có thể về trang đang mở dở (PIM_04 về /pim/addEmployee), menu PIM trang nào cũng có
            EmployeeListPageObject employeeListPage = dashboardPage.openSidebarMenu("PIM", EmployeeListPageObject.class);
            employeeListPage.searchEmployeeById(employeeId);
            // PIM_08 đã xóa trong test, PIM_04 không lưu được: không còn gì để xóa.
            // Site chậm, chưa có kết quả tìm thì hàm ném lỗi, xuống catch để ghi cảnh báo
            if (!employeeListPage.isEmployeeFoundAfterSearch()) {
                log.info("Không còn nhân viên {}, bỏ qua bước xóa", employeeId);
                return;
            }
            employeeListPage.clickToDeleteIconByEmployeeId(employeeId);
            employeeListPage.clickToYesDeleteButton();
            // Chờ toast để chắc server đã xóa xong rồi mới đóng trình duyệt
            employeeListPage.getSuccessToastMessage();
            log.info("Đã xóa nhân viên {}", employeeId);
        } catch (Exception e) {
            // Xóa lỗi không làm fail test (không che kết quả thật), chỉ ghi log
            log.warn("Không xóa được nhân viên {}: {}", employeeId, e.getMessage());
            // Ghi thêm vào report để người đọc Allure biết còn dữ liệu rác trên site
            scenario.log("CẢNH BÁO: không xóa được nhân viên " + employeeId + ": " + e.getMessage());
        }
    }

    // Chạy sau cùng, kể cả khi fail
    @After(order = 0)
    public void closeBrowser(Scenario scenario) {
        DriverFactory.quitDriver();
        log.info("===== KẾT THÚC: {} - {}", scenario.getName(), scenario.getStatus());
    }
}