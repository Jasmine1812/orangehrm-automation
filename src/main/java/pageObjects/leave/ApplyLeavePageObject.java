package pageObjects.leave;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;
import pageUIs.leave.ApplyLeavePageUI;

public class ApplyLeavePageObject extends BasePage {

    public ApplyLeavePageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInLeaveTypeDropdown(String leaveType) {
        // Lớp phủ loading hiện cùng lúc với form: thấy dropdown rồi mới chờ lớp phủ biến mất
        waitForElementVisible(BasePageUI.DROPDOWN_BY_LABEL, "Leave Type");
        waitForFormLoaderInvisible();
        selectItemInDropdownByLabel("Leave Type", leaveType);
    }

    public void inputToFromDateTextbox(String fromDate) {
        inputToTextboxByLabel("From Date", fromDate);
    }

    public void inputToToDateTextbox(String toDate) {
        inputToTextboxByLabel("To Date", toDate);
    }

    public void inputToCommentsTextarea(String comment) {
        inputToTextareaByLabel("Comments", comment);
    }

    public void clickToApplyButton() {
        clickToButtonByText("Apply");
    }

    public String getNoLeaveBalanceMessage() {
        return getElementText(ApplyLeavePageUI.NO_LEAVE_BALANCE_MESSAGE);
    }
}
