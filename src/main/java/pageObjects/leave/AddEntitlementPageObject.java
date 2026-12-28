package pageObjects.leave;

import commons.BasePage;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;

public class AddEntitlementPageObject extends BasePage {

    public AddEntitlementPageObject(WebDriver driver) {
        super(driver);
    }

    // Mặc định đã chọn Individual Employee nên chỉ cần chọn nhân viên
    public void selectItemInEmployeeNameAutocomplete(String employeeName) {
        waitForFormLoaderInvisible();
        selectItemInAutocompleteByLabel("Employee Name", employeeName);
    }

    public void selectItemInLeaveTypeDropdown(String leaveType) {
        selectItemInDropdownByLabel("Leave Type", leaveType);
    }

    public void selectItemInLeavePeriodDropdown(String leavePeriod) {
        // Trang tự chọn kỳ hiện tại sau khi tải; chờ xong rồi mới chọn, nếu không kỳ vừa chọn bị ghi đè
        waitForDropdownDefaultSelected("Leave Period");
        selectItemInDropdownByLabel("Leave Period", leavePeriod);
    }

    public void inputToEntitlementTextbox(String entitlement) {
        inputToTextboxByLabel("Entitlement", entitlement);
    }

    // Save mở hộp thoại "Updating Entitlement", phải bấm Confirm mới lưu; lưu xong chuyển sang danh sách entitlement
    public EntitlementsPageObject clickToSaveAndConfirmButton() {
        clickToButtonByText("Save");
        clickToButtonByText("Confirm");
        return PageGenerator.getPage(EntitlementsPageObject.class, driver);
    }
}
