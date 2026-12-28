package pageUIs.login;

public final class LoginPageUI {
    public static final String USERNAME_TEXTBOX = "name=username";
    public static final String PASSWORD_TEXTBOX = "name=password";
    public static final String LOGIN_BUTTON = "css=button[type='submit']";
    // Thông báo chung khi sai tài khoản
    public static final String ERROR_MESSAGE = "xpath=//p[contains(@class,'oxd-alert-content-text')]";

    private LoginPageUI() {
    }
}