package stepDefinitions.admin;

import commons.PageGenerator;
import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.Employee;
import models.SystemUser;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import pageObjects.admin.AddUserPageObject;
import pageObjects.admin.EditUserPageObject;
import pageObjects.admin.SystemUsersPageObject;
import pageObjects.dashboard.DashboardPageObject;
import utilities.DataFakerHelper;

public class AdminSteps {
    private final TestContext context;
    private SystemUsersPageObject systemUsersPage;
    private AddUserPageObject addUserPage;

    public AdminSteps(TestContext context) {
        this.context = context;
    }

    // ===== Thêm user =====

    @Given("The user is on the Add User page")
    public void theUserIsOnTheAddUserPage() {
        systemUsersPage = openSystemUsersPage();
        addUserPage = systemUsersPage.clickToAddButton();
    }

    @When("The user adds a new user with role {string}, status {string} and password {string}")
    public void theUserAddsANewUser(String userRole, String status, String password) {
        SystemUser systemUser = new SystemUser(DataFakerHelper.getUsername(), password, userRole, status);
        // Lưu để bước tìm kiếm, đăng nhập và kiểm danh sách lấy ra dùng
        context.getScenarioContext().set("systemUser", systemUser);
        inputUserInformation(systemUser);
        systemUsersPage = addUserPage.clickToSaveButton();
    }

    // Tiền điều kiện: thêm user và chờ về danh sách để chắc server đã lưu
    @Given("A new user has been added with role {string}, status {string} and password {string}")
    public void aNewUserHasBeenAdded(String userRole, String status, String password) {
        theUserIsOnTheAddUserPage();
        theUserAddsANewUser(userRole, status, password);
        systemUsersPage.waitForSystemUsersPageLoaded();
    }

    @When("The user saves the user without entering any information")
    public void theUserSavesTheUserWithoutEnteringAnyInformation() {
        addUserPage.clickToSaveButton();
    }

    @When("The user adds another user with the same username")
    public void theUserAddsAnotherUserWithTheSameUsername() {
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        // Nhập đủ các ô giống user đã có, chỉ để thấy lỗi trùng Username
        inputUserInformation(systemUser);
        addUserPage.clickToSaveButton();
    }

    // ===== Tìm, sửa, xóa =====

    @When("The user searches for the user by username")
    public void theUserSearchesForTheUserByUsername() {
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        // Mở lại qua menu: hàm mở menu chờ trang tải xong, tránh tìm khi danh sách sau Save còn đang tải
        systemUsersPage = openSystemUsersPage();
        systemUsersPage.searchUserByUsername(systemUser.username());
    }

    @When("The user changes the user status to {string}")
    public void theUserChangesTheUserStatusTo(String status) {
        theUserSearchesForTheUserByUsername();
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        EditUserPageObject editUserPage = systemUsersPage.clickToEditIconByUsername(systemUser.username());
        editUserPage.selectItemInStatusDropdown(status);
        systemUsersPage = editUserPage.clickToSaveButton();
    }

    @When("The user deletes the user")
    public void theUserDeletesTheUser() {
        theUserSearchesForTheUserByUsername();
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        systemUsersPage.clickToDeleteIconByUsername(systemUser.username());
        systemUsersPage.clickToYesDeleteButton();
    }

    // ===== Kiểm tra =====

    @Then("The user list should show the user information")
    public void theUserListShouldShowTheUserInformation() {
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(systemUsersPage.getTableCellTextByColumnName("Username", "1"), systemUser.username(), "[Admin] - list username");
        softAssert.assertEquals(systemUsersPage.getTableCellTextByColumnName("User Role", "1"), systemUser.userRole(), "[Admin] - list user role");
        softAssert.assertEquals(systemUsersPage.getTableCellTextByColumnName("Employee Name", "1"), employee.fullName(), "[Admin] - list employee name");
        softAssert.assertEquals(systemUsersPage.getTableCellTextByColumnName("Status", "1"), systemUser.status(), "[Admin] - list status");
        softAssert.assertAll();
    }

    @Then("The username error message should be {string}")
    public void theUsernameErrorMessageShouldBe(String expectedMessage) {
        // Kèm lỗi thực tế vào message để biết sai thế nào khi fail
        Assert.assertTrue(addUserPage.isUsernameErrorMessageDisplayed(expectedMessage),
                "[Admin] - username error, actual: " + addUserPage.getUsernameErrorMessage());
    }

    // ===== Hàm phụ (private, không phải step) =====

    // Mở System Users từ trang hiện tại
    private SystemUsersPageObject openSystemUsersPage() {
        DashboardPageObject currentPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
        return currentPage.openSidebarMenu("Admin", SystemUsersPageObject.class);
    }

    // Điền form Add User; nhân viên do bước "A new employee has been added" tạo và lưu
    private void inputUserInformation(SystemUser systemUser) {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        addUserPage.selectItemInUserRoleDropdown(systemUser.userRole());
        addUserPage.selectItemInEmployeeNameAutocomplete(employee.fullName());
        addUserPage.selectItemInStatusDropdown(systemUser.status());
        addUserPage.inputToUsernameTextbox(systemUser.username());
        addUserPage.inputToPasswordTextbox(systemUser.password());
        addUserPage.inputToConfirmPasswordTextbox(systemUser.password());
    }
}
