package pageUIs.leave;

public final class LeaveListPageUI {
    // Icon x trên các chip trạng thái đang chọn ở ô "Show Leave with Status" (mặc định có chip Pending Approval)
    public static final String STATUS_CHIP_REMOVE_ICON = "css=.oxd-multiselect-chips-area .oxd-chip .bi-x";
    // Dòng có tên nhân viên; tên không có tên đệm bị chèn 2 dấu cách ("First  Last") nên dùng normalize-space
    public static final String ROW_BY_EMPLOYEE_NAME = "xpath=//div[@class='oxd-table-card'][.//div[normalize-space()='%s']]";
    // Nút trên dòng có tên nhân viên; %s thứ nhất là tên nhân viên, %s thứ hai là chữ trên nút: Approve, Reject
    public static final String ROW_BUTTON_BY_EMPLOYEE_NAME = "xpath=//div[@class='oxd-table-card'][.//div[normalize-space()='%s']]//button[normalize-space()='%s']";

    private LeaveListPageUI() {
    }
}
