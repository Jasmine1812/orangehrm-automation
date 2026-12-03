package stepDefinitions;

import config.ConfigReader;
import context.TestContext;
import driver.DriverFactory;
// Chọn đúng của io.cucumber.java, không chọn của TestNG hay JUnit
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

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

    // Với @After, order lớn chạy TRƯỚC: chụp ảnh (1) khi browser còn mở, rồi mới đóng (0)
    @After(order = 1)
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

    // Chạy sau cùng, kể cả khi fail
    @After(order = 0)
    public void closeBrowser(Scenario scenario) {
        DriverFactory.quitDriver();
        log.info("===== KẾT THÚC: {} - {}", scenario.getName(), scenario.getStatus());
    }

    // Chạy một lần khi runner xong; bắt buộc static
    @AfterAll
    public static void killDriverProcesses() {
        DriverFactory.killDriverProcesses();
    }
}