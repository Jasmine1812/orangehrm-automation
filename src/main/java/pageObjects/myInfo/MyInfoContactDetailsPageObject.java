package pageObjects.myInfo;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;

public class MyInfoContactDetailsPageObject extends BasePage {

    public MyInfoContactDetailsPageObject(WebDriver driver) {
        super(driver);
    }

    // Form tải dữ liệu cũ dưới lớp phủ loading; nhập trước khi tải xong thì bị dữ liệu cũ ghi đè.
    // Không chờ ô có giá trị được vì các ô có thể đang trống thật
    public void waitForContactDetailsLoaded() {
        waitForUrlContains("/pim/contactDetails");
        // Lớp phủ hiện cùng lúc với form: thấy ô nhập rồi mới chờ lớp phủ biến mất
        waitForElementVisible(BasePageUI.TEXTBOX_BY_LABEL, "Work Email");
        waitForFormLoaderInvisible();
    }

    public void inputToWorkEmailTextbox(String workEmail) {
        waitForContactDetailsLoaded();
        inputToTextboxByLabel("Work Email", workEmail);
    }

    public void clickToSaveButton() {
        clickToButtonByText("Save");
    }

    public String getWorkEmailErrorMessage() {
        return getFieldErrorMessageByLabel("Work Email");
    }
}
