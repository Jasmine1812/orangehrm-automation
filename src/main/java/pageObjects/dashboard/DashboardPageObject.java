package pageObjects.dashboard;

import commons.BasePage;
import org.openqa.selenium.WebDriver;

public class DashboardPageObject extends BasePage {

    // public để PageGenerator gọi được
    public DashboardPageObject(WebDriver driver) {
        super(driver);
    }

    // Gọi sau khi đăng nhập đúng: đăng nhập hỏng thì lỗi báo ngay tại đây, kèm URL hiện tại
    public void waitForDashboardLoaded() {
        waitForUrlContains("/dashboard/index");
    }
}