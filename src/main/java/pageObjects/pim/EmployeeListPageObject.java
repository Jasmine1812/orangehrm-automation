package pageObjects.pim;

import commons.BasePage;
import org.openqa.selenium.WebDriver;
import pageUIs.pim.EmployeeListPageUI;

public class EmployeeListPageObject extends BasePage {

    public EmployeeListPageObject(WebDriver driver) {
        super(driver);
    }

    public void searchEmployeeById(String employeeId) {
        inputToTextboxByLabel("Employee Id", employeeId);
        clickToButtonByText("Search");
    }

    // Phải chọn từ gợi ý; chỉ gõ tên mà không chọn thì ô báo "Invalid"
    public void searchEmployeeByName(String fullName) {
        selectItemInAutocompleteByLabel("Employee Name", fullName);
        clickToButtonByText("Search");
    }

    public boolean isEmployeeRowDisplayed(String employeeId) {
        return isElementDisplayed(EmployeeListPageUI.EMPLOYEE_ROW_BY_ID, employeeId);
    }

    public void clickToDeleteIconByEmployeeId(String employeeId) {
        clickToElement(EmployeeListPageUI.DELETE_ICON_BY_EMPLOYEE_ID, employeeId);
    }

    public void clickToYesDeleteButton() {
        clickToButtonByText("Yes, Delete");
    }
}
