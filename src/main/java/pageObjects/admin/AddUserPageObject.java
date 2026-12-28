package pageObjects.admin;

import commons.BasePage;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;

public class AddUserPageObject extends BasePage {

    public AddUserPageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInUserRoleDropdown(String userRole) {
        // Trang danh sách cũng có ô lọc "User Role": chưa sang trang Add User thì bắt nhầm ô lọc
        waitForUrlContains("/admin/saveSystemUser");
        // Đây là thao tác đầu tiên trên form: chờ lớp phủ loading biến mất, nếu không click bị chặn
        waitForFormLoaderInvisible();
        selectItemInDropdownByLabel("User Role", userRole);
    }

    // Phải chọn từ gợi ý, chỉ gõ thì ô báo "Invalid"
    public void selectItemInEmployeeNameAutocomplete(String employeeName) {
        selectItemInAutocompleteByLabel("Employee Name", employeeName);
    }

    public void selectItemInStatusDropdown(String status) {
        selectItemInDropdownByLabel("Status", status);
    }

    public void inputToUsernameTextbox(String username) {
        inputToTextboxByLabel("Username", username);
    }

    public void inputToPasswordTextbox(String password) {
        inputToTextboxByLabel("Password", password);
    }

    public void inputToConfirmPasswordTextbox(String confirmPassword) {
        inputToTextboxByLabel("Confirm Password", confirmPassword);
    }

    // Lưu xong site quay về System Users; không chờ chuyển trang để step còn kịp đọc toast
    public SystemUsersPageObject clickToSaveButton() {
        waitForFormLoaderInvisible();
        clickToButtonByText("Save");
        return PageGenerator.getPage(SystemUsersPageObject.class, driver);
    }

    // Lỗi trùng Username do server trả về sau khi gõ xong, phải chờ đúng text rồi mới đọc
    public String getUsernameErrorMessage(String expectedMessage) {
        return getFieldErrorMessageByLabelAfterWait("Username", expectedMessage);
    }
}
