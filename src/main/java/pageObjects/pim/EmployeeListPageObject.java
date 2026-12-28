package pageObjects.pim;

import commons.BasePage;
import commons.BasePageUI;
import org.openqa.selenium.WebDriver;
import pageUIs.pim.EmployeeListPageUI;

public class EmployeeListPageObject extends BasePage {
    // Nhãn kết quả khi tìm theo Employee Id (Id là duy nhất nên chỉ có 1 hoặc không có)
    private static final String ONE_RECORD_FOUND = "(1) Record Found";
    private static final String NO_RECORDS_FOUND = "No Records Found";

    public EmployeeListPageObject(WebDriver driver) {
        super(driver);
    }

    public void searchEmployeeById(String employeeId) {
        inputToTextboxByLabel("Employee Id", employeeId);
        clickToButtonByText("Search");
    }

    // Phải chọn từ gợi ý; chỉ gõ tên mà không chọn thì ô báo "Invalid"
    public void searchEmployeeByName(String fullName) {
        selectItemInAutocompleteByLabel("Employee Name", fullName);
        clickToButtonByText("Search");
    }

    // Gọi sau searchEmployeeById. Không chờ chữ "Found" chung chung vì nhãn của danh sách cũ cũng có chữ đó.
    // Site chậm, không thấy cả hai nhãn thì ném TimeoutException, không trả false (tránh hiểu nhầm là đã xóa)
    public boolean isEmployeeFoundAfterSearch() {
        waitForRecordsFoundText(ONE_RECORD_FOUND, NO_RECORDS_FOUND);
        // Chỉ kết luận "không còn" khi thấy đúng nhãn No Records Found
        return getListElementSize(BasePageUI.RECORDS_FOUND_TEXT, NO_RECORDS_FOUND) == 0;
    }

    public void clickToDeleteIconByEmployeeId(String employeeId) {
        clickToElement(EmployeeListPageUI.DELETE_ICON_BY_EMPLOYEE_ID, employeeId);
    }

    public void clickToYesDeleteButton() {
        clickToButtonByText("Yes, Delete");
    }
}
