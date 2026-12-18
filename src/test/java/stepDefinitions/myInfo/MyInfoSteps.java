package stepDefinitions.myInfo;

import commons.PageGenerator;
import context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import models.PersonalDetails;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;
import pageObjects.myInfo.MyInfoContactDetailsPageObject;
import pageObjects.myInfo.MyInfoPersonalDetailsPageObject;
import utilities.DataFakerHelper;
import utilities.JsonHelper;

public class MyInfoSteps {
    private final TestContext context;
    private MyInfoPersonalDetailsPageObject personalDetailsPage;
    private MyInfoContactDetailsPageObject contactDetailsPage;

    public MyInfoSteps(TestContext context) {
        this.context = context;
    }

    @Given("The user is on the My Info page")
    public void theUserIsOnTheMyInfoPage() {
        DashboardPageObject currentPage = PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
        personalDetailsPage = currentPage.openSidebarMenu("My Info", MyInfoPersonalDetailsPageObject.class);
    }

    // ===== Personal Details =====

    @When("The user updates the personal details with data from {string}")
    public void theUserUpdatesThePersonalDetailsWithDataFrom(String fileName) {
        PersonalDetails personalDetails = JsonHelper.readTestData(fileName, PersonalDetails.class);
        // Lưu để bước kiểm sau khi tải lại trang so sánh
        context.getScenarioContext().set("personalDetails", personalDetails);
        personalDetailsPage.inputToOtherIdTextbox(personalDetails.otherId());
        personalDetailsPage.selectItemInNationalityDropdown(personalDetails.nationality());
        personalDetailsPage.selectItemInMaritalStatusDropdown(personalDetails.maritalStatus());
        personalDetailsPage.checkToGenderRadio(personalDetails.gender());
        personalDetailsPage.clickToPersonalDetailsSaveButton();
    }

    @When("The user reloads the page")
    public void theUserReloadsThePage() {
        personalDetailsPage.refreshPage();
    }

    @When("The user saves the personal details with an empty first name")
    public void theUserSavesThePersonalDetailsWithAnEmptyFirstName() {
        personalDetailsPage.clearFirstNameTextbox();
        personalDetailsPage.clickToPersonalDetailsSaveButton();
    }

    // ===== Contact Details =====

    @When("The user saves the contact details with work email {string}")
    public void theUserSavesTheContactDetailsWithWorkEmail(String workEmail) {
        contactDetailsPage = personalDetailsPage.openEmployeeTab("Contact Details", MyInfoContactDetailsPageObject.class);
        contactDetailsPage.inputToWorkEmailTextbox(workEmail);
        contactDetailsPage.clickToSaveButton();
    }

    // ===== Attachments =====

    @When("The user adds the attachment {string}")
    public void theUserAddsTheAttachment(String fileName) {
        String comment = DataFakerHelper.getShortComment();
        context.getScenarioContext().set("attachmentComment", comment);
        personalDetailsPage.clickToAddAttachmentButton();
        personalDetailsPage.uploadAttachmentFile(fileName);
        personalDetailsPage.inputToAttachmentCommentTextarea(comment);
        personalDetailsPage.clickToAttachmentSaveButton();
    }

    // ===== Kiểm tra =====

    @Then("The personal details should keep the new values")
    public void thePersonalDetailsShouldKeepTheNewValues() {
        PersonalDetails personalDetails = context.getScenarioContext().get("personalDetails", PersonalDetails.class);
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(personalDetailsPage.getOtherIdTextboxValue(), personalDetails.otherId(), "[MyInfo] - other id");
        softAssert.assertEquals(personalDetailsPage.getSelectedNationality(), personalDetails.nationality(), "[MyInfo] - nationality");
        softAssert.assertEquals(personalDetailsPage.getSelectedMaritalStatus(), personalDetails.maritalStatus(), "[MyInfo] - marital status");
        softAssert.assertTrue(personalDetailsPage.isGenderRadioSelected(personalDetails.gender()), "[MyInfo] - gender " + personalDetails.gender());
        softAssert.assertAll();
    }

    @Then("The first name error message should be {string}")
    public void theFirstNameErrorMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(personalDetailsPage.getFirstNameErrorMessage(), expectedMessage, "[MyInfo] - first name error");
    }

    @Then("The work email error message should be {string}")
    public void theWorkEmailErrorMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(contactDetailsPage.getWorkEmailErrorMessage(), expectedMessage, "[MyInfo] - work email error");
    }

    @Then("The attachment list should show the file {string}")
    public void theAttachmentListShouldShowTheFile(String fileName) {
        String comment = context.getScenarioContext().get("attachmentComment", String.class);
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        softAssert.assertEquals(personalDetailsPage.getAttachmentFileNameInFirstRow(), fileName, "[MyInfo] - attachment file name");
        softAssert.assertEquals(personalDetailsPage.getAttachmentDescriptionInFirstRow(), comment, "[MyInfo] - attachment description");
        softAssert.assertAll();
    }
}
