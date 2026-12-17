package pageObjects.leave;

import commons.BasePage;
import org.openqa.selenium.WebDriver;

public class EntitlementsPageObject extends BasePage {

    public EntitlementsPageObject(WebDriver driver) {
        super(driver);
    }

    // Sau Confirm, toast hiện trước rồi site mới chuyển sang danh sách entitlement của nhân viên
    public void waitForEntitlementsPageLoaded() {
        waitForUrlContains("/leave/viewLeaveEntitlements");
        waitForLoadingSpinnerInvisible();
    }

    public String getLeaveTypeInFirstRow() {
        waitForEntitlementsPageLoaded();
        return getTableCellTextByColumnName("Leave Type", "1");
    }

    public String getDaysInFirstRow() {
        waitForEntitlementsPageLoaded();
        return getTableCellTextByColumnName("Days", "1");
    }
}
