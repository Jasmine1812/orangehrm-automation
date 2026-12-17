package pageObjects.myInfo;

import commons.BasePage;
import org.openqa.selenium.WebDriver;

public class MyInfoContactDetailsPageObject extends BasePage {

    public MyInfoContactDetailsPageObject(WebDriver driver) {
        super(driver);
    }

    public void inputToWorkEmailTextbox(String workEmail) {
        // Form tải dữ liệu cũ dưới lớp phủ loading; nhập trước khi tải xong thì bị dữ liệu cũ ghi đè
        waitForFormLoaderInvisible();
        inputToTextboxByLabel("Work Email", workEmail);
    }

    public void clickToSaveButton() {
        clickToButtonByText("Save");
    }

    public String getWorkEmailErrorMessage() {
        return getFieldErrorMessageByLabel("Work Email");
    }
}
