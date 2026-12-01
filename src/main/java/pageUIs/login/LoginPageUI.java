package pageUIs.login;

public final class LoginPageUI {
    public static final String USERNAME_TEXTBOX = "name=username";
    public static final String PASSWORD_TEXTBOX = "name=password";
    public static final String LOGIN_BUTTON = "css=button[type='submit']";
    // Thông báo chung khi sai tài khoản
    public static final String ERROR_MESSAGE = "css=.oxd-alert-content-text";
    // Thông báo dưới từng ô; %s là name của ô: username hoặc password
    public static final String FIELD_ERROR_MESSAGE = "xpath=//input[@name='%s']/ancestor::div[contains(@class,'oxd-input-group')]/span";

    private LoginPageUI() {
    }
}