package stepDefinitions.login;

import commons.PageGenerator;
import config.ConfigReader;
import context.TestContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.login.LoginPageObject;

public class LoginSteps {
    private final TestContext context;
    private LoginPageObject loginPage;
    private DashboardPageObject dashboardPage;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("The user is on the login page")
    public void theUserIsOnTheLoginPage() {
        // Tạo page ở đây, không tạo trong constructor, để chắc chắn Hooks đã mở trình duyệt
        loginPage = PageGenerator.getPage(LoginPageObject.class, context.getDriver());
    }

    @When("The user logs in with the admin account")
    public void theUserLogsInWithTheAdminAccount() {
        // Tài khoản lấy từ config, không ghi trong feature
        dashboardPage = loginPage.loginToSystem(
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }

    @When("The user logs in with username {string} and password {string}")
    public void theUserLogsInWith(String username, String password) {
        loginPage.loginToSystem(username, password);
    }

    @Then("The page header should be {string}")
    public void thePageHeaderShouldBe(String expectedHeader) {
        // TestNG: giá trị thực tế trước, mong đợi sau
        Assert.assertEquals(dashboardPage.getPageHeaderText(), expectedHeader, "[Login] - page header");
    }

    @Then("The login error message should be {string}")
    public void theLoginErrorMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMessage, "[Login] - error message");
    }

    @Then("The username and password error messages should be {string}")
    public void theFieldErrorMessagesShouldBe(String expectedMessage) {
        // Kiểm nhiều field nên dùng SoftAssert: field đầu sai vẫn kiểm tiếp field sau
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(loginPage.getFieldErrorMessage("username"), expectedMessage, "[Login] - username");
        softAssert.assertEquals(loginPage.getFieldErrorMessage("password"), expectedMessage, "[Login] - password");
        // Giai đoạn 1: gọi assertAll ở cuối chính bước này
        softAssert.assertAll();
    }

    @And("The page URL should contain {string}")
    public void thePageURLShouldContain(String expectedPath) {
        String actualURL = dashboardPage.getPageUrl();
        Assert.assertTrue(actualURL.contains(expectedPath), "[Login] - page URL: " + actualURL);
    }

    @And("The user should still be on the login page")
    @Then("The user should be on the login page")
    public void theUserShouldStillBeOnTheLoginPage() {
        Assert.assertTrue(loginPage.isLoginButtonDisplayed(), "[Login] - login button");
    }

    @When("The user logs out")
    public void theUserLogsOut() {
        loginPage = dashboardPage.logoutToSystem(LoginPageObject.class);
    }

    @When("The user opens the page {string} without logging in")
    public void theUserOpensThePageWithoutLoggingIn(String path) {
        loginPage.openPageUrl(ConfigReader.get("url") + path);
    }

}
