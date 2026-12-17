package pageObjects.admin;

import commons.BasePage;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;

public class EditUserPageObject extends BasePage {

    public EditUserPageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInStatusDropdown(String status) {
        // Form Edit User tải dữ liệu user cũ, lớp phủ loading che form lúc đó
        waitForFormLoaderInvisible();
        selectItemInDropdownByLabel("Status", status);
    }

    public SystemUsersPageObject clickToSaveButton() {
        waitForFormLoaderInvisible();
        clickToButtonByText("Save");
        return PageGenerator.getPage(SystemUsersPageObject.class, driver);
    }
}
