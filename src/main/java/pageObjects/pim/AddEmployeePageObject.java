package pageObjects.pim;

import commons.BasePage;
import commons.BasePageUI;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;
import pageUIs.pim.AddEmployeePageUI;

public class AddEmployeePageObject extends BasePage {

    public AddEmployeePageObject(WebDriver driver) {
        super(driver);
    }

    public void inputToFirstNameTextbox(String firstName) {
        inputToTextboxByName("firstName", firstName);
    }

    public void inputToLastNameTextbox(String lastName) {
        inputToTextboxByName("lastName", lastName);
    }

    public void inputToEmployeeIdTextbox(String employeeId) {
        // Trang tự điền Employee Id sau khi tải; chờ có rồi mới xóa, nếu không giá trị tự sinh sẽ ghi đè lên
        waitForTextboxValueNotEmpty(BasePageUI.TEXTBOX_BY_LABEL, "Employee Id");
        inputToTextboxByLabel("Employee Id", employeeId);
    }

    public void clickToCreateLoginDetailsSwitch() {
        waitForFormLoaderInvisible();
        clickToElement(AddEmployeePageUI.CREATE_LOGIN_DETAILS_SWITCH);
    }

    public void inputToUsernameTextbox(String username) {
        inputToTextboxByLabel("Username", username);
    }

    public void checkToEnabledStatusRadio() {
        checkToRadioByLabel("Enabled");
    }

    public void inputToPasswordTextbox(String password) {
        inputToTextboxByLabel("Password", password);
    }

    public void inputToConfirmPasswordTextbox(String confirmPassword) {
        inputToTextboxByLabel("Confirm Password", confirmPassword);
    }

    // Không chờ chuyển trang ở đây để step còn kịp đọc toast; PersonalDetailsPageObject tự chờ khi lấy dữ liệu
    public PersonalDetailsPageObject clickToSaveButton() {
        // Lớp phủ loading còn thì click bị chặn (ElementClickInterceptedException)
        waitForFormLoaderInvisible();
        clickToButtonByText("Save");
        return PageGenerator.getPage(PersonalDetailsPageObject.class, driver);
    }

    public String getFirstNameErrorMessage() {
        return getFieldErrorMessageByName("firstName");
    }

    public String getLastNameErrorMessage() {
        return getFieldErrorMessageByName("lastName");
    }

    public String getConfirmPasswordErrorMessage() {
        return getFieldErrorMessageByLabel("Confirm Password");
    }
}
