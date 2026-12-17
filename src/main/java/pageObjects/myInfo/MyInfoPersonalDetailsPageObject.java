package pageObjects.myInfo;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;
import pageUIs.myInfo.MyInfoPersonalDetailsPageUI;

public class MyInfoPersonalDetailsPageObject extends BasePage {

    public MyInfoPersonalDetailsPageObject(WebDriver driver) {
        super(driver);
    }

    // Ô First Name hiện rỗng trước rồi mới có dữ liệu, sau đó lớp phủ loading còn che form một lúc
    public void waitForPersonalDetailsLoaded() {
        waitForUrlContains("/pim/viewPersonalDetails");
        waitForTextboxValueNotEmpty(BasePageUI.TEXTBOX_BY_NAME, "firstName");
        waitForFormLoaderInvisible();
    }

    // ===== Personal Details =====

    public void inputToOtherIdTextbox(String otherId) {
        waitForPersonalDetailsLoaded();
        inputToTextboxByLabel("Other Id", otherId);
    }

    public void selectItemInNationalityDropdown(String nationality) {
        selectItemInDropdownByLabel("Nationality", nationality);
    }

    public void selectItemInMaritalStatusDropdown(String maritalStatus) {
        selectItemInDropdownByLabel("Marital Status", maritalStatus);
    }

    public void checkToGenderRadio(String gender) {
        checkToRadioByLabel(gender);
    }

    public void clearFirstNameTextbox() {
        waitForPersonalDetailsLoaded();
        inputToTextboxByName("firstName", "");
    }

    // Trang có 3 nút Save; nút đầu tiên là của phần Personal Details
    public void clickToPersonalDetailsSaveButton() {
        clickToButtonByText("Save");
    }

    // Tải lại trang để kiểm dữ liệu đã thật sự lưu trên server
    public void refreshPage() {
        refreshCurrentPage();
        waitForPersonalDetailsLoaded();
    }

    public String getOtherIdTextboxValue() {
        return getTextboxValueByLabel("Other Id");
    }

    public String getSelectedNationality() {
        return getSelectedItemInDropdownByLabel("Nationality");
    }

    public String getSelectedMaritalStatus() {
        return getSelectedItemInDropdownByLabel("Marital Status");
    }

    public boolean isGenderRadioSelected(String gender) {
        return isRadioSelectedByLabel(gender);
    }

    public String getFirstNameErrorMessage() {
        return getFieldErrorMessageByName("firstName");
    }

    // ===== Attachments =====

    // Nút "+ Add" của phần Attachments là nút Add duy nhất trên trang
    public void clickToAddAttachmentButton() {
        waitForPersonalDetailsLoaded();
        clickToButtonByText("Add");
    }

    public void uploadAttachmentFile(String fileName) {
        uploadFiles(MyInfoPersonalDetailsPageUI.ATTACHMENT_FILE_INPUT, fileName);
    }

    public void inputToAttachmentCommentTextarea(String comment) {
        inputToTextareaByLabel("Comment", comment);
    }

    public void clickToAttachmentSaveButton() {
        clickToElement(MyInfoPersonalDetailsPageUI.ATTACHMENT_SAVE_BUTTON);
    }

    // Nhân viên mới chỉ có một file nên file đó nằm ở dòng đầu
    public String getAttachmentFileNameInFirstRow() {
        return getTableCellTextByColumnName("File Name", "1");
    }

    public String getAttachmentDescriptionInFirstRow() {
        return getTableCellTextByColumnName("Description", "1");
    }
}
