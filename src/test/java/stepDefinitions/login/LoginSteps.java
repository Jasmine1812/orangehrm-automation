package stepDefinitions.login;

import commons.PageGenerator;
import config.ConfigReader;
import context.TestContext;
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

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        // Tạo page ở đây, không tạo trong constructor, để chắc chắn Hooks đã mở trình duyệt
        loginPage = PageGenerator.getPage(LoginPageObject.class, context.getDriver());
    }

    @When("the user logs in with the admin account")
    public void theUserLogsInWithTheAdminAccount() {
        // Tài khoản lấy từ config, không ghi trong feature
        dashboardPage = loginPage.loginToSystem(
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsInWith(String username, String password) {
        loginPage.loginToSystem(username, password);
    }

    @Then("the page header should be {string}")
    public void thePageHeaderShouldBe(String expectedHeader) {
        // TestNG: giá trị thực tế trước, mong đợi sau
        Assert.assertEquals(dashboardPage.getPageHeaderText(), expectedHeader, "[Login] - page header");
    }

    @Then("the login error message should be {string}")
    public void theLoginErrorMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMessage, "[Login] - error message");
    }

    @Then("the username and password error messages should be {string}")
    public void theFieldErrorMessagesShouldBe(String expectedMessage) {
        // Kiểm nhiều field nên dùng SoftAssert: field đầu sai vẫn kiểm tiếp field sau
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(loginPage.getFieldErrorMessage("username"), expectedMessage, "[Login] - username");
        softAssert.assertEquals(loginPage.getFieldErrorMessage("password"), expectedMessage, "[Login] - password");
        // Giai đoạn 1: gọi assertAll ở cuối chính bước này
        softAssert.assertAll();
    }
}
