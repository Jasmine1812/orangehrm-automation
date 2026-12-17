package pageObjects.admin;

import commons.BasePage;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;
import pageUIs.admin.SystemUsersPageUI;

public class SystemUsersPageObject extends BasePage {

    public SystemUsersPageObject(WebDriver driver) {
        super(driver);
    }

    // Menu Admin không có tab "Add User" trên topbar, phải bấm nút "+ Add" trên trang danh sách
    public AddUserPageObject clickToAddButton() {
        clickToButtonByText("Add");
        return PageGenerator.getPage(AddUserPageObject.class, driver);
    }

    public void searchUserByUsername(String username) {
        inputToTextboxByLabel("Username", username);
        clickToButtonByText("Search");
    }

    // Lưu xong ở Add/Edit User thì site mới quay về danh sách: chờ để chắc server đã lưu
    public void waitForSystemUsersPageLoaded() {
        waitForUrlContains("/admin/viewSystemUsers");
        waitForLoadingSpinnerInvisible();
    }

    public EditUserPageObject clickToEditIconByUsername(String username) {
        clickToElement(SystemUsersPageUI.EDIT_ICON_BY_USERNAME, username);
        return PageGenerator.getPage(EditUserPageObject.class, driver);
    }

    public void clickToDeleteIconByUsername(String username) {
        clickToElement(SystemUsersPageUI.DELETE_ICON_BY_USERNAME, username);
    }

    public void clickToYesDeleteButton() {
        clickToButtonByText("Yes, Delete");
    }
}
