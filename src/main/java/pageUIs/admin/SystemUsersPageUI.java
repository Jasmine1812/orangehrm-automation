package pageUIs.admin;

public final class SystemUsersPageUI {
    // Icon bút chì trên dòng có Username; %s là Username
    public static final String EDIT_ICON_BY_USERNAME = "xpath=//div[@class='oxd-table-card']//div[text()='%s']/ancestor::div[@role='row']//i[contains(@class,'bi-pencil')]";
    // Icon thùng rác trên dòng có Username; %s là Username
    public static final String DELETE_ICON_BY_USERNAME = "xpath=//div[@class='oxd-table-card']//div[text()='%s']/ancestor::div[@role='row']//i[contains(@class,'bi-trash')]";

    private SystemUsersPageUI() {
    }
}
