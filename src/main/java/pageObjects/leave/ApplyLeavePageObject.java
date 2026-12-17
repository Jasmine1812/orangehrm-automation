package pageObjects.leave;

import commons.BasePage;
import org.openqa.selenium.WebDriver;
import pageUIs.leave.ApplyLeavePageUI;

public class ApplyLeavePageObject extends BasePage {

    public ApplyLeavePageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInLeaveTypeDropdown(String leaveType) {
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
