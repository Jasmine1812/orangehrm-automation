package stepDefinitions.commons;

import commons.PageGenerator;
import context.TestContext;
import io.cucumber.java.en.Then;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import pageObjects.dashboard.DashboardPageObject;

import java.util.List;

/**
 * Các bước dùng chung cho mọi module: toast, kết quả tìm kiếm, lỗi dưới ô, menu.
 */
public class CommonSteps {
    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    @Then("The success message should be {string}")
    public void theSuccessMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(getCurrentPage().getSuccessToastMessage(), expectedMessage, "[Common] - success message");
    }

    @Then("The info message should be {string}")
    public void theInfoMessageShouldBe(String expectedMessage) {
        Assert.assertEquals(getCurrentPage().getInfoToastMessage(), expectedMessage, "[Common] - info message");
    }

    @Then("The search result should be {string}")
    public void theSearchResultShouldBe(String expectedText) {
        Assert.assertTrue(getCurrentPage().isRecordsFoundTextDisplayed(expectedText), "[Common] - search result: " + expectedText);
    }

    // Feature liệt kê label các ô (mỗi dòng một label); kiểm mọi ô đều có cùng một lỗi
    @Then("These fields should show the error message {string}:")
    public void theseFieldsShouldShowTheErrorMessage(String expectedMessage, List<String> fieldLabels) {
        SoftAssert softAssert = context.getScenarioContext().getSoftAssert();
        // Duyệt dữ liệu test từ feature, không phải logic nghiệp vụ
        for (String fieldLabel : fieldLabels) {
            softAssert.assertEquals(getCurrentPage().getFieldErrorMessageByLabel(fieldLabel), expectedMessage, "[Common] - error of " + fieldLabel);
        }
        softAssert.assertAll();
    }

    @Then("The sidebar menu should not show {string}")
    public void theSidebarMenuShouldNotShow(String menuName) {
        Assert.assertTrue(getCurrentPage().isSidebarMenuUndisplayed(menuName), "[Common] - sidebar menu still shows: " + menuName);
    }

    // Hàm toast/bảng nằm ở BasePage nên page nào cũng gọi được; page object chỉ giữ driver nên tạo từ driver đang mở
    private DashboardPageObject getCurrentPage() {
        return PageGenerator.getPage(DashboardPageObject.class, context.getDriver());
    }
}
