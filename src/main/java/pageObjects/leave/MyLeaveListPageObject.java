package pageObjects.leave;

import commons.BasePage;
import org.openqa.selenium.WebDriver;

public class MyLeaveListPageObject extends BasePage {

    public MyLeaveListPageObject(WebDriver driver) {
        super(driver);
    }

    // Nhân viên mới chỉ có một đơn nên đơn đó nằm ở dòng đầu
    public String getStatusInFirstRow() {
        return getTableCellTextByColumnName("Status", "1");
    }
}
