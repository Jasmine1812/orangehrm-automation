package context;

import org.openqa.selenium.WebDriver;

/**
 * PicoContainer tạo một TestContext mới cho mỗi scenario và truyền vào Hooks, Steps.
 */
public class TestContext {
    // Hooks gán driver sau khi mở trình duyệt
    private WebDriver driver;
    private final ScenarioContext scenarioContext = new ScenarioContext();

    public WebDriver getDriver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public ScenarioContext getScenarioContext() {
        return scenarioContext;
    }
}