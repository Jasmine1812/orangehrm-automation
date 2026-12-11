package pageUIs.pim;

public final class EmployeeListPageUI {
    // Dòng có Employee Id; %s là Employee Id
    public static final String EMPLOYEE_ROW_BY_ID = "xpath=//div[@class='oxd-table-card']//div[text()='%s']";
    // Icon thùng rác trên dòng có Employee Id; %s là Employee Id
    public static final String DELETE_ICON_BY_EMPLOYEE_ID = "xpath=//div[@class='oxd-table-card']//div[text()='%s']/ancestor::div[@role='row']//i[contains(@class,'bi-trash')]";

    private EmployeeListPageUI() {
    }
}
