package pageObjects.login;

import commons.BasePage;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;
import pageObjects.dashboard.DashboardPageObject;
import pageUIs.login.LoginPageUI;

public class LoginPageObject extends BasePage {

    // public để PageGenerator gọi được; driver đã có trong BasePage nên không khai báo lại
    public LoginPageObject(WebDriver driver) {
        super(driver);
    }

    public void enterToUsernameTextbox(String username) {
        sendKeyToElement(LoginPageUI.USERNAME_TEXTBOX, username);
    }

    public void enterToPasswordTextbox(String password) {
        sendKeyToElement(LoginPageUI.PASSWORD_TEXTBOX, password);
    }

    // Đăng nhập đúng thì sang Dashboard nên trả về page mới; trường hợp sai thì bỏ qua giá trị trả về
    public DashboardPageObject clickToLoginButton() {
        clickToElement(LoginPageUI.LOGIN_BUTTON);
        return PageGenerator.getPage(DashboardPageObject.class, driver);
    }

    // Gộp 3 thao tác, các module sau dùng lại để đăng nhập
    public DashboardPageObject loginToSystem(String username, String password) {
        enterToUsernameTextbox(username);
        enterToPasswordTextbox(password);
        return clickToLoginButton();
    }

    public String getErrorMessage() {
        return getElementText(LoginPageUI.ERROR_MESSAGE);
    }

    // fieldName là name của ô (username, password): đọc đúng lỗi nằm dưới ô đó
    public String getFieldErrorMessage(String fieldName) {
        return getFieldErrorMessageByName(fieldName);
    }

    // Kiểm cả URL: trang khác cũng có thể có nút type='submit' nên chỉ thấy nút thì chưa đủ
    public boolean isLoginPageDisplayed() {
        return isUrlContains("/auth/login") && isElementDisplayed(LoginPageUI.LOGIN_BUTTON);
    }
}
