package pageObjects.dashboard;

import commons.BasePage;
import org.openqa.selenium.WebDriver;
import pageUIs.dashboard.DashboardPageUI;

public class DashboardPageObject extends BasePage {

    // public để PageGenerator gọi được
    public DashboardPageObject(WebDriver driver) {
        super(driver);
    }

    public String getHeaderText() {
        return getElementText(DashboardPageUI.HEADER_TEXT);
    }
}