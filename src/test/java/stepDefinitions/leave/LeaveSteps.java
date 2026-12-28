package stepDefinitions.leave;

import commons.PageGenerator;
import config.ConfigReader;
import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.Employee;
import models.LeaveRequest;
import models.SystemUser;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.leave.AddEntitlementPageObject;
import pageObjects.leave.ApplyLeavePageObject;
import pageObjects.leave.AssignLeavePageObject;
import pageObjects.leave.EntitlementsPageObject;
import pageObjects.leave.LeaveListPageObject;
import pageObjects.leave.MyLeaveListPageObject;
import pageObjects.login.LoginPageObject;
import utilities.DataFakerHelper;
import utilities.DateHelper;

import java.time.LocalDate;

public class LeaveSteps {
    private final TestContext context;
    private EntitlementsPageObject entitlementsPage;
    private AssignLeavePageObject assignLeavePage;
    private ApplyLeavePageObject applyLeavePage;
    private LeaveListPageObject leaveListPage;

    public LeaveSteps(TestContext context) {
        this.context = context;
    }

    // Giai đoạn 2: mọi bước Then ghi lỗi vào SoftAssert của scenario; Hooks gọi assertAll() một lần ở @After
    private SoftAssert verify() {
        return context.getScenarioContext().getSoftAssert();
    }

    // ===== Entitlement =====

    @When("The user adds {string} days of {string} leave entitlement for the employee")
    public void theUserAddsLeaveEntitlementForTheEmployee(String entitlement, String leaveType) {
        // Kỳ phép chứa ngày sẽ xin nghỉ: chạy cuối năm thì ngày làm việc kế tiếp có thể sang năm sau
        addLeaveEntitlement(entitlement, leaveType, DateHelper.getLeavePeriod(DateHelper.getNextWorkingDay()));
    }

    // Tiền điều kiện: cấp phép và chờ sang danh sách entitlement để chắc đã lưu
    @Given("The employee has been given {string} days of {string} leave")
    public void theEmployeeHasBeenGivenLeave(String entitlement, String leaveType) {
        // Bình thường chỉ có 1 kỳ; chạy ngày 31/12 thì cấp cho cả kỳ hiện tại và kỳ sau
        for (String leavePeriod : DateHelper.getLeavePeriodsForNextWorkingDay()) {
            addLeaveEntitlement(entitlement, leaveType, leavePeriod);
            entitlementsPage.waitForEntitlementsPageLoaded();
        }
    }

    private void addLeaveEntitlement(String entitlement, String leaveType, String leavePeriod) {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        AddEntitlementPageObject addEntitlementPage = openLeaveModule()
                .openTopbarSubMenu("Entitlements", "Add Entitlements", AddEntitlementPageObject.class);
        addEntitlementPage.selectItemInEmployeeNameAutocomplete(employee.fullName());
        addEntitlementPage.selectItemInLeaveTypeDropdown(leaveType);
        addEntitlementPage.selectItemInLeavePeriodDropdown(leavePeriod);
        addEntitlementPage.inputToEntitlementTextbox(entitlement);
        entitlementsPage = addEntitlementPage.clickToSaveAndConfirmButton();
    }

    // ===== Assign Leave (Admin) =====

    @Given("The user is on the Assign Leave page")
    public void theUserIsOnTheAssignLeavePage() {
        assignLeavePage = openLeaveModule().openTopbarMenu("Assign Leave", AssignLeavePageObject.class);
    }

    // Nhập cả ngày trước khi kiểm số dư, vì số dư tính theo kỳ phép chứa ngày nghỉ
    @When("The user enters one working day of {string} leave for the employee")
    public void theUserEntersOneWorkingDayOfLeaveForTheEmployee(String leaveType) {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        LeaveRequest leaveRequest = createOneDayLeaveRequest(leaveType);
        assignLeavePage.selectItemInEmployeeNameAutocomplete(employee.fullName());
        assignLeavePage.selectItemInLeaveTypeDropdown(leaveRequest.leaveType());
        assignLeavePage.inputToFromDateTextbox(leaveRequest.fromDate());
        assignLeavePage.inputToToDateTextbox(leaveRequest.toDate());
        assignLeavePage.inputToCommentsTextarea(leaveRequest.comment());
    }

    @When("The user submits the assigned leave")
    public void theUserSubmitsTheAssignedLeave() {
        assignLeavePage.clickToAssignButton();
    }

    @When("The user enters a to date before the from date")
    public void theUserEntersAToDateBeforeTheFromDate() {
        LocalDate toDate = DateHelper.getNextWorkingDay();
        // From Date sau To Date một ngày
        assignLeavePage.inputToFromDateTextbox(DateHelper.toSiteFormat(toDate.plusDays(1)));
        assignLeavePage.inputToToDateTextbox(DateHelper.toSiteFormat(toDate));
        assignLeavePage.clickToAssignButton();
    }

    // ===== Apply (nhân viên ESS) =====

    @When("The user opens the Apply Leave page")
    public void theUserOpensTheApplyLeavePage() {
        applyLeavePage = openLeaveModule().openTopbarMenu("Apply", ApplyLeavePageObject.class);
    }

    @When("The user applies for one working day of {string} leave")
    public void theUserAppliesForOneWorkingDayOfLeave(String leaveType) {
        theUserOpensTheApplyLeavePage();
        LeaveRequest leaveRequest = createOneDayLeaveRequest(leaveType);
        applyLeavePage.selectItemInLeaveTypeDropdown(leaveRequest.leaveType());
        applyLeavePage.inputToFromDateTextbox(leaveRequest.fromDate());
        applyLeavePage.inputToToDateTextbox(leaveRequest.toDate());
        applyLeavePage.inputToCommentsTextarea(leaveRequest.comment());
        applyLeavePage.clickToApplyButton();
    }

    // Tiền điều kiện của Leave_06, Leave_07: nhân viên tự nộp đơn, rồi Admin đăng nhập lại để duyệt
    @Given("The employee has applied for one working day of {string} leave")
    public void theEmployeeHasAppliedForOneWorkingDayOfLeave(String leaveType) {
        SystemUser systemUser = context.getScenarioContext().get("systemUser", SystemUser.class);
        LoginPageObject loginPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver())
                .logoutToSystem(LoginPageObject.class);
        loginPage.loginToSystem(systemUser.username(), systemUser.password()).waitForDashboardLoaded();
        theUserAppliesForOneWorkingDayOfLeave(leaveType);
        // Chờ toast để chắc đơn đã lưu rồi mới đăng xuất
        applyLeavePage.getSuccessToastMessage();
        loginPage = applyLeavePage.logoutToSystem(LoginPageObject.class);
        loginPage.loginToSystem(ConfigReader.get("admin.username"), ConfigReader.get("admin.password")).waitForDashboardLoaded();
    }

    // ===== Leave List (Admin) =====

    @When("The user searches the leave list for the employee with status {string}")
    public void theUserSearchesTheLeaveListForTheEmployeeWithStatus(String status) {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        LeaveRequest leaveRequest = context.getScenarioContext().get("leaveRequest", LeaveRequest.class);
        leaveListPage = openLeaveModule();
        leaveListPage.searchLeave(status, leaveRequest.fromDate(), leaveRequest.toDate(), employee.fullName());
    }

    @When("The user approves the leave of the employee")
    public void theUserApprovesTheLeaveOfTheEmployee() {
        theUserSearchesTheLeaveListForTheEmployeeWithStatus(LeaveRequest.STATUS_PENDING_APPROVAL);
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        leaveListPage.clickToApproveButtonByEmployeeName(employee.fullName());
    }

    @When("The user rejects the leave of the employee")
    public void theUserRejectsTheLeaveOfTheEmployee() {
        theUserSearchesTheLeaveListForTheEmployeeWithStatus(LeaveRequest.STATUS_PENDING_APPROVAL);
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        leaveListPage.clickToRejectButtonByEmployeeName(employee.fullName());
    }

    // ===== Kiểm tra =====

    @Then("The entitlement list should show {string} days of {string} leave")
    public void theEntitlementListShouldShowDaysOfLeave(String expectedDays, String expectedLeaveType) {
        entitlementsPage.waitForEntitlementsPageLoaded();
        verify().assertEquals(entitlementsPage.getLeaveTypeInFirstRow(), expectedLeaveType, "[Leave] - entitlement leave type");
        verify().assertEquals(entitlementsPage.getDaysInFirstRow(), expectedDays, "[Leave] - entitlement days");
    }

    @Then("The leave balance should be {string}")
    public void theLeaveBalanceShouldBe(String expectedBalance) {
        verify().assertEquals(assignLeavePage.getLeaveBalanceText(expectedBalance), expectedBalance, "[Leave] - leave balance");
    }

    @Then("The to date error message should be {string}")
    public void theToDateErrorMessageShouldBe(String expectedMessage) {
        verify().assertEquals(assignLeavePage.getToDateErrorMessage(), expectedMessage, "[Leave] - to date error");
    }

    @Then("The leave status should be {string}")
    public void theLeaveStatusShouldBe(String expectedStatus) {
        Employee employee = context.getScenarioContext().get("employee", Employee.class);
        verify().assertEquals(leaveListPage.getStatusByEmployeeName(employee.fullName()), expectedStatus, "[Leave] - leave list status");
    }

    @Then("My leave list should show the leave with status {string}")
    public void myLeaveListShouldShowTheLeaveWithStatus(String expectedStatus) {
        MyLeaveListPageObject myLeaveListPage = openLeaveModule().openTopbarMenu("My Leave", MyLeaveListPageObject.class);
        verify().assertEquals(myLeaveListPage.getStatusInFirstRow(), expectedStatus, "[Leave] - my leave status");
    }

    @Then("The apply leave message should be {string}")
    public void theApplyLeaveMessageShouldBe(String expectedMessage) {
        verify().assertEquals(applyLeavePage.getNoLeaveBalanceMessage(), expectedMessage, "[Leave] - apply leave message");
    }

    // ===== Hàm phụ (private, không phải step) =====

    // Mở menu Leave từ trang hiện tại: Admin vào Leave List, ESS vào My Leave.
    // Trả về LeaveListPageObject chỉ để bấm tab trên topbar (hàm ở BasePage), ESS không dùng hàm riêng của Leave List
    private LeaveListPageObject openLeaveModule() {
        DashboardPageObject currentPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
        return currentPage.openSidebarMenu("Leave", LeaveListPageObject.class);
    }

    // Đơn nghỉ một ngày làm việc kế tiếp; lưu vào ScenarioContext để bước tìm đơn dùng lại ngày
    private LeaveRequest createOneDayLeaveRequest(String leaveType) {
        String leaveDate = DateHelper.toSiteFormat(DateHelper.getNextWorkingDay());
        LeaveRequest leaveRequest = new LeaveRequest(leaveType, leaveDate, leaveDate, DataFakerHelper.getShortComment());
        context.getScenarioContext().set("leaveRequest", leaveRequest);
        return leaveRequest;
    }
}
