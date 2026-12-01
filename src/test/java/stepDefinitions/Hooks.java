package stepDefinitions;

import config.ConfigReader;
import context.TestContext;
import driver.DriverFactory;
// Chọn đúng của io.cucumber.java, không chọn của TestNG hay JUnit
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;

public class Hooks {
    private final TestContext context;

    // PicoContainer truyền vào cùng TestContext với các class Steps
    public Hooks(TestContext context) {
        this.context = context;
    }

    // Chạy trước mỗi scenario: mở trình duyệt và vào trang
    @Before
    public void openBrowser() {
        context.setDriver(DriverFactory.initDriver());
        context.getDriver().get(ConfigReader.get("url"));
    }

    // Chạy sau mỗi scenario, kể cả khi fail
    @After
    public void closeBrowser() {
        DriverFactory.quitDriver();
    }

    // Chạy một lần khi runner xong; bắt buộc static
    @AfterAll
    public static void killDriverProcesses() {
        DriverFactory.killDriverProcesses();
    }
}