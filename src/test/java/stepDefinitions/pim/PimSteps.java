package stepDefinitions.pim;

import commons.PageGenerator;
import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.Employee;
import models.SystemUser;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.login.LoginPageObject;
import pageObjects.pim.AddEmployeePageObject;
import pageObjects.pim.EmployeeListPageObject;
import pageObjects.pim.PersonalDetailsPageObject;
import utilities.DataFakerHelper;

public class PimSteps {
    private final TestContext context;
    private AddEmployeePageObject addEmployeePage;
    private PersonalDetailsPageObject personalDetailsPage;
    private EmployeeListPageObject employeeListPage;

    public PimSteps(TestContext context) {
        this.context = context;
    }

    // ===== Thêm nhân viên =====

    @Given("The user is on the Add Employee page")
    public void theUserIsOnTheAddEmployeePage() {
        employeeListPage = openEmployeeListPage();
        addEmployeePage = employeeListPage.openTopbarMenu("Add Employee", AddEmployeePageObject.class);
    }

    @When("The user adds a new employee with required information")
    public void theUserAddsANewEmployeeWithRequiredInformation() {
        inputNewEmployeeInformation();
        personalDetailsPage = addEmployeePage.clickToSaveButton();
    }

    @Given("A new employee has been added")
    public void aNewEmployeeHasBeenAdded() {
        theUserIsOnTheAddEmployeePage();
        theUserAddsANewEmployeeWithRequiredInformation();
        // Tiền điều kiện: chờ trang Personal Details tải xong để chắc nhân viên đã lưu
        personalDetailsPage.waitForPersonalDetailsLoaded();
    }

    @When("The user saves the employee without entering any information")
    public void theUserSavesTheEmployeeWithoutEnteringAnyInformation() {
        addEmployeePage.clickToSaveButton();
    }

    @When("The user adds a new employee with login details, password {string} and confirm password {string}")
    public void theUserAddsANewEmployeeWithLoginDetails(String password, String confirmPassword) {
        inputNewEmployeeInformation();
        SystemUser systemUser = new SystemUser(DataFakerHelper.getUsername(), password);
        // Lưu để bước đăng nhập bằng tài khoản mới lấy ra dùng
        context.getScenarioContext().set("systemUser", systemUser);
        addEmployeePage.clickToCreateLoginDetailsSwitch();
        addEmployeePage.inputToUsernameTextbox(systemUser.username());
        addEmployeePage.checkToEnabledStatusRadio();
        addEmployeePage.inputToPasswordTextbox(password);
        addEmployeePage.inputToConfirmPasswordTextbox(confirmPassword);
        personalDetailsPage = addEmployeePage.clickToSaveButton();
    }

    @When("The user logs in with the new employee account")
    public void theUserLogsInWithTheNewEmployeeAccount() {
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        LoginPageObject loginPage = PageGenerator.getPage(LoginPageObject.class, context.getDriver());
        loginPage.loginToSystem(systemUser.username(), systemUser.password());
    }

    // ===== Sửa, tìm, xóa =====

    @When("The user changes the employee last name")
    public void theUserChangesTheEmployeeLastName() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        Employee updatedEmployee = employee.withLastName(DataFakerHelper.getLastName());
        // Ghi đè dữ liệu cũ: bước kiểm danh sách so với họ mới; Employee Id không đổi nên hook vẫn xóa được
        context.getScenarioContext().set("employee", updatedEmployee);
        personalDetailsPage.inputToLastNameTextbox(updatedEmployee.lastName());
        personalDetailsPage.clickToSaveButton();
    }

    @When("The user searches for the employee by name")
    public void theUserSearchesForTheEmployeeByName() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        employeeListPage = openEmployeeListPage();
        employeeListPage.searchEmployeeByName(employee.fullName());
    }

    @When("The user searches for the employee by employee id")
    public void theUserSearchesForTheEmployeeByEmployeeId() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        employeeListPage = openEmployeeListPage();
        employeeListPage.searchEmployeeById(employee.employeeId());
    }

    @When("The user searches for a non-existent employee id")
    public void theUserSearchesForANonExistentEmployeeId() {
        employeeListPage = openEmployeeListPage();
        // Id mới sinh theo thời gian nên chưa có nhân viên nào dùng
        employeeListPage.searchEmployeeById(DataFakerHelper.getEmployeeId());
    }

    @When("The user deletes the employee")
    public void theUserDeletesTheEmployee() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        employeeListPage = openEmployeeListPage();
        employeeListPage.searchEmployeeById(employee.employeeId());
        employeeListPage.clickToDeleteIconByEmployeeId(employee.employeeId());
        employeeListPage.clickToYesDeleteButton();
    }

    // ===== Kiểm tra =====

    // Hàm lấy toast ở BasePage nên page nào gọi cũng được; personalDetailsPage luôn có trong các TC dùng bước này
    @Then("The success message should be {string}")
    public void theSuccessMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(personalDetailsPage.getSuccessToastMessage(), expectedMessage, "[PIM] - success message");
    }

    @Then("The info message should be {string}")
    public void theInfoMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(employeeListPage.getInfoToastMessage(), expectedMessage, "[PIM] - info message");
    }

    @Then("The Personal Details page should show the new employee information")
    public void thePersonalDetailsPageShouldShowTheNewEmployeeInformation() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        // Kiểm nhiều field nên dùng SoftAssert
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(personalDetailsPage.getFirstNameTextboxValue(), employee.firstName(), "[PIM] - first name");
        softAssert.assertEquals(personalDetailsPage.getLastNameTextboxValue(), employee.lastName(), "[PIM] - last name");
        softAssert.assertEquals(personalDetailsPage.getEmployeeIdTextboxValue(), employee.employeeId(), "[PIM] - employee id");
        softAssert.assertAll();
    }

    @Then("The first name and last name error messages should be {string}")
    public void theFirstNameAndLastNameErrorMessagesShouldBe(String expectedMessage) {
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(addEmployeePage.getFirstNameErrorMessage(), expectedMessage, "[PIM] - first name error");
        softAssert.assertEquals(addEmployeePage.getLastNameErrorMessage(), expectedMessage, "[PIM] - last name error");
        softAssert.assertAll();
    }

    @Then("The confirm password error message should be {string}")
    public void theConfirmPasswordErrorMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(addEmployeePage.getConfirmPasswordErrorMessage(), expectedMessage, "[PIM] - confirm password error");
    }

    @Then("The search result should be {string}")
    public void theSearchResultShouldBe(String expectedText) {
        Assert.assertTrue(employeeListPage.isRecordsFoundTextDisplayed(expectedText), "[PIM] - search result: " + expectedText);
    }

    @Then("The employee list should show the employee information")
    public void theEmployeeListShouldShowTheEmployeeInformation() {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(employeeListPage.getTableCellTextByColumnName("Id", "1"), employee.employeeId(), "[PIM] - list id");
        softAssert.assertEquals(employeeListPage.getTableCellTextByColumnName("First (& Middle) Name", "1"), employee.firstName(), "[PIM] - list first name");
        softAssert.assertEquals(employeeListPage.getTableCellTextByColumnName("Last Name", "1"), employee.lastName(), "[PIM] - list last name");
        softAssert.assertAll();
    }

    // ===== Hàm phụ (private, không phải step) =====

    // Mở Employee List từ trang hiện tại; page object chỉ giữ driver nên tạo từ driver được
    private EmployeeListPageObject openEmployeeListPage() {
        DashboardPageObject currentPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
        return currentPage.openSidebarMenu("PIM", EmployeeListPageObject.class);
    }

    // Sinh nhân viên, lưu vào ScenarioContext rồi nhập vào form Add Employee
    private void inputNewEmployeeInformation() {
        Employee employee = DataFakerHelper.getEmployee();
        // Lưu trước khi Save: hook dọn dữ liệu cần Employee Id kể cả khi bước sau fail
        context.getScenarioContext().set("employee", employee);
        addEmployeePage.inputToFirstNameTextbox(employee.firstName());
        addEmployeePage.inputToLastNameTextbox(employee.lastName());
        addEmployeePage.inputToEmployeeIdTextbox(employee.employeeId());
    }
}
