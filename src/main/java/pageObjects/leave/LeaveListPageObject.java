package pageObjects.leave;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;
import pageUIs.leave.LeaveListPageUI;

public class LeaveListPageObject extends BasePage {

    public LeaveListPageObject(WebDriver driver) {
        super(driver);
    }

    // Lọc đúng một đơn: theo trạng thái, khoảng ngày và tên nhân viên
    public void searchLeave(String status, String fromDate, String toDate, String employeeName) {
        // Trang tự điền From Date, To Date sau khi tải; chờ xong rồi mới nhập, nếu không ngày vừa nhập bị ghi đè
        waitForTextboxValueNotEmpty(BasePageUI.TEXTBOX_BY_LABEL, "From Date");
        removeAllStatusChips();
        selectItemInDropdownByLabel("Show Leave with Status", status);
        inputToTextboxByLabel("From Date", fromDate);
        inputToTextboxByLabel("To Date", toDate);
        selectItemInAutocompleteByLabel("Employee Name", employeeName);
        clickToButtonByText("Search");
        waitForLoadingSpinnerInvisible();
    }

    // Đã lọc đúng một đơn nên đơn đó nằm ở dòng đầu
    public String getStatusByEmployeeName(String employeeName) {
        // Bảng cũ (trước khi Search) vẫn còn một lúc: chờ dòng của nhân viên hiện ra rồi mới đọc
        waitForElementVisible(LeaveListPageUI.ROW_BY_EMPLOYEE_NAME, employeeName);
        return getTableCellTextByColumnName("Status", "1");
    }

    public void clickToApproveButtonByEmployeeName(String employeeName) {
        clickToElement(LeaveListPageUI.ROW_BUTTON_BY_EMPLOYEE_NAME, employeeName, "Approve");
    }

    public void clickToRejectButtonByEmployeeName(String employeeName) {
        clickToElement(LeaveListPageUI.ROW_BUTTON_BY_EMPLOYEE_NAME, employeeName, "Reject");
    }

    // Bỏ các trạng thái đang chọn sẵn để chỉ lọc theo trạng thái truyền vào
    private void removeAllStatusChips() {
        // Bấm x của chip đầu tiên, lặp đúng bằng số chip đang có
        for (int chipCount = getListElementSize(LeaveListPageUI.STATUS_CHIP_REMOVE_ICON); chipCount > 0; chipCount--) {
            clickToElement(LeaveListPageUI.STATUS_CHIP_REMOVE_ICON);
        }
    }
}
