package pageObjects.admin;

import commons.BasePage;
import commons.BasePageUI;
import commons.PageGenerator;
import org.openqa.selenium.WebDriver;

public class EditUserPageObject extends BasePage {

    public EditUserPageObject(WebDriver driver) {
        super(driver);
    }

    public void selectItemInStatusDropdown(String status) {
        // Chờ đã sang trang Edit (URL có id user ở cuối): trang danh sách cũng có ô "Status", chưa sang thì bắt nhầm ô lọc
        waitForUrlContains("/admin/saveSystemUser/");
        // Ô Username có dữ liệu cũ nghĩa là form đã tải xong; chờ loader ngay thì loader có thể chưa kịp hiện (Firefox)
        waitForTextboxValueNotEmpty(BasePageUI.TEXTBOX_BY_LABEL, "Username");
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
