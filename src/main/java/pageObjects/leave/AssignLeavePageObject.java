package pageObjects.leave;

import commons.BasePage;
import org.openqa.selenium.WebDriver;
import pageUIs.leave.AssignLeavePageUI;

public class AssignLeavePageObject extends BasePage {

    public AssignLeavePageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInEmployeeNameAutocomplete(String employeeName) {
        waitForFormLoaderInvisible();
        selectItemInAutocompleteByLabel("Employee Name", employeeName);
    }

    public void selectItemInLeaveTypeDropdown(String leaveType) {
        selectItemInDropdownByLabel("Leave Type", leaveType);
    }

    public String getLeaveBalanceText() {
        return getElementText(AssignLeavePageUI.LEAVE_BALANCE_TEXT);
    }

    // Số dư hiện 0.00 trước, tải xong mới ra số thật: chờ đúng text
    public boolean isLeaveBalanceTextDisplayed(String leaveBalance) {
        return isElementTextDisplayed(AssignLeavePageUI.LEAVE_BALANCE_TEXT, leaveBalance);
    }

    public void inputToFromDateTextbox(String fromDate) {
        waitForFormLoaderInvisible();
        inputToTextboxByLabel("From Date", fromDate);
    }

    public void inputToToDateTextbox(String toDate) {
        inputToTextboxByLabel("To Date", toDate);
    }

    public void inputToCommentsTextarea(String comment) {
        inputToTextareaByLabel("Comments", comment);
    }

    public void clickToAssignButton() {
        clickToButtonByText("Assign");
    }

    public String getToDateErrorMessage() {
        return getFieldErrorMessageByLabel("To Date");
    }
}
