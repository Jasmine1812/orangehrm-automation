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

    // Số dư hiện 0.00 trước, tải xong mới ra số thật: chờ đúng text rồi mới đọc
    public String getLeaveBalanceText(String expectedBalance) {
        return getElementTextAfterWait(AssignLeavePageUI.LEAVE_BALANCE_TEXT, expectedBalance);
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
