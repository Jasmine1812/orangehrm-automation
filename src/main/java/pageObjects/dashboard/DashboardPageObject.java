package pageObjects.dashboard;

import commons.BasePage;
import org.openqa.selenium.WebDriver;

public class DashboardPageObject extends BasePage {

    // public để PageGenerator gọi được
    public DashboardPageObject(WebDriver driver) {
        super(driver);
    }
}