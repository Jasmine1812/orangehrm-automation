package pageObjects.pim;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;

public class PersonalDetailsPageObject extends BasePage {

    public PersonalDetailsPageObject(WebDriver driver) {
        super(driver);
    }

    public String getFirstNameTextboxValue() {
        waitForPersonalDetailsLoaded();
        return getTextboxValueByName("firstName");
    }

    public String getLastNameTextboxValue() {
        waitForPersonalDetailsLoaded();
        return getTextboxValueByName("lastName");
    }

    public String getEmployeeIdTextboxValue() {
        waitForPersonalDetailsLoaded();
        return getTextboxValueByLabel("Employee Id");
    }

    public void inputToLastNameTextbox(String lastName) {
        waitForPersonalDetailsLoaded();
        inputToTextboxByName("lastName", lastName);
    }

    // Trang có 2 nút Save; nút đầu tiên là của phần Personal Details
    public void clickToSaveButton() {
        clickToButtonByText("Save");
    }

    // public: step "A new employee has been added" gọi để chắc nhân viên đã lưu xong
    public void waitForPersonalDetailsLoaded() {
        // Toast hiện khi còn ở trang Add Employee, khoảng 2-3 giây sau mới chuyển sang trang này
        waitForUrlContains("/pim/viewPersonalDetails");
        // Ô First Name hiện rỗng trước, rồi mới được điền dữ liệu
        waitForTextboxValueNotEmpty(BasePageUI.TEXTBOX_BY_NAME, "firstName");
        // Dữ liệu đã có nhưng lớp phủ loading vẫn còn một lúc
        waitForFormLoaderInvisible();
    }
}
