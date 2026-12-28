package commons;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cha của mọi page object, bọc các thao tác Selenium dùng chung.
 */
// abstract: không cho new BasePage() trực tiếp, chỉ để page con kế thừa
public abstract class BasePage {
    // protected: page con dùng được; final: gán một lần, không đổi sang driver khác
    protected final WebDriver driver;
    // private: chỉ các hàm wait trong BasePage dùng
    private final WebDriverWait longWait;
    // Wait ngắn, dùng để kiểm tra element có hiển thị không
    private final WebDriverWait shortWait;

    // protected: chỉ page con gọi được, qua super(driver)
    protected BasePage(WebDriver driver) {
        // this.driver là biến của class, driver là tham số truyền vào
        this.driver = driver;
        // Chờ tối đa LONG_TIMEOUT giây, điều kiện đạt sớm thì chạy tiếp ngay
        this.longWait = new WebDriverWait(driver, Duration.ofSeconds(GlobalConstants.LONG_TIMEOUT));
        // Chờ tối đa SHORT_TIMEOUT giây
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(GlobalConstants.SHORT_TIMEOUT));
    }

    // ===== Locator =====

    // Chuyển chuỗi "css=..." thành By; private vì chỉ BasePage cần dùng
    private By getByLocator(String locator, String... params) {
        // Có params thì thay vào %s; không có thì giữ nguyên, tránh lỗi nếu locator chứa ký tự %
        String fullLocator = params.length == 0 ? locator : String.format(locator, (Object[]) params);

        // Số 2: chỉ cắt ở dấu = đầu tiên, giữ nguyên các dấu = phía sau của XPath
        String[] parts = fullLocator.split("=", 2);

        // Không có dấu = nghĩa là quên viết tiền tố
        if (parts.length < 2) {
            throw new IllegalArgumentException("Locator thiếu tiền tố: " + fullLocator
                    + ". Chỉ dùng: css=, xpath=, id=, name=, class=");
        }

        // Đưa về chữ thường để "CSS=", "Css=" đều dùng được
        String prefix = parts[0].trim().toLowerCase();
        String value = parts[1].trim();

        // Mỗi tiền tố ứng với một kiểu By
        return switch (prefix) {
            case "css" -> By.cssSelector(value);
            case "xpath" -> By.xpath(value);
            case "id" -> By.id(value);
            case "name" -> By.name(value);
            case "class" -> By.className(value);
            // Tiền tố lạ thì báo lỗi, kèm locator để biết sai ở đâu
            default -> throw new IllegalArgumentException("Tiền tố không hỗ trợ: " + prefix
                    + " trong locator: " + fullLocator + ". Chỉ dùng: css=, xpath=, id=, name=, class=");
        };
    }

    // ===== Wait =====

    // Chờ element hiển thị rồi trả về element đó
    protected WebElement waitForElementVisible(String locator, String... params) {
        return longWait.until(ExpectedConditions.visibilityOfElementLocated(getByLocator(locator, params)));
    }

    // Chờ element hiển thị và không bị disabled
    protected WebElement waitForElementClickable(String locator, String... params) {
        return longWait.until(ExpectedConditions.elementToBeClickable(getByLocator(locator, params)));
    }

    // Chờ element biến mất (ví dụ icon loading); quá LONG_TIMEOUT thì ném TimeoutException
    protected boolean waitForElementInvisible(String locator, String... params) {
        return longWait.until(ExpectedConditions.invisibilityOfElementLocated(getByLocator(locator, params)));
    }

    // ===== Thao tác =====

    // Chờ click được rồi mới click
    protected void clickToElement(String locator, String... params) {
        try {
            waitForElementClickable(locator, params).click();
            // Bảng/danh sách vẽ lại đúng lúc giữa tìm và click (sau khi Search): tìm lại và click thêm một lần
        } catch (StaleElementReferenceException e) {
            waitForElementClickable(locator, params).click();
        }
    }

    // value đứng trước params vì varargs phải là tham số cuối cùng
    protected void sendKeyToElement(String locator, String value, String... params) {
        // Giữ element trong biến để chỉ phải tìm một lần
        WebElement element = waitForElementVisible(locator, params);
        // Ctrl + A rồi Delete: xóa giá trị cũ, ổn định hơn clear() với ô nhập Vue của OrangeHRM
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        element.sendKeys(value);
    }

    // ===== Lấy dữ liệu =====

    // Lấy text đang hiển thị của element
    protected String getElementText(String locator, String... params) {
        return waitForElementVisible(locator, params).getText();
    }

    // ===== Kiểm tra =====

    // Chỉ trả true/false, không assert; assert nằm ở step
    protected boolean isElementDisplayed(String locator, String... params) {
        try {
            // Dùng shortWait để không chờ lâu khi element không có
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(getByLocator(locator, params)));
            return true;
            // Hết thời gian mà chưa hiển thị thì coi như không hiển thị
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ===== Trang =====

    // Mở một địa chỉ
    public void openPageUrl(String url) {
        driver.get(url);
    }

    // Lấy tiêu đề trang
    protected String getPageTitle() {
        return driver.getTitle();
    }

    // Lấy địa chỉ hiện tại
    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    // Tải lại trang
    protected void refreshCurrentPage() {
        driver.navigate().refresh();
    }

    // ===== Wait bổ sung =====

    // Chờ element có trong HTML, không cần hiển thị (radio, checkbox, input file bị ẩn)
    protected WebElement waitForElementPresence(String locator, String... params) {
        return longWait.until(ExpectedConditions.presenceOfElementLocated(getByLocator(locator, params)));
    }

    // Chờ tất cả element khớp locator hiển thị
    protected List<WebElement> waitForListElementVisible(String locator, String... params) {
        return longWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(getByLocator(locator, params)));
    }

    // ===== Danh sách =====

    // Đếm ngay số element, không chờ; không có thì trả 0
    protected int getListElementSize(String locator, String... params) {
        return driver.findElements(getByLocator(locator, params)).size();
    }

    // Lấy text của tất cả element
    protected List<String> getListElementText(String locator, String... params) {
        List<String> texts = new ArrayList<>();
        for (WebElement element : waitForListElementVisible(locator, params)) {
            texts.add(element.getText().trim());
        }
        return texts;
    }

    // ===== Lấy giá trị =====

    // Lấy thuộc tính viết trong HTML, ví dụ placeholder
    protected String getElementAttributeValue(String locator, String attributeName, String... params) {
        return waitForElementPresence(locator, params).getDomAttribute(attributeName);
    }

    // Lấy giá trị đang có trong ô nhập: getText() của input luôn rỗng nên phải lấy property value
    protected String getTextboxValue(String locator, String... params) {
        return waitForElementVisible(locator, params).getDomProperty("value");
    }

    // ===== Dropdown (OrangeHRM dùng div, không dùng thẻ select) =====

    // Chọn một giá trị; params chỉ áp dụng cho parentLocator
    protected void selectItemInCustomDropdown(String parentLocator, String itemLocator, String expectedItem,
                                              String... params) {
        // Mở dropdown
        clickToElement(parentLocator, params);
        // Gom các giá trị đã duyệt để in ra khi không tìm thấy
        List<String> itemTexts = new ArrayList<>();
        for (WebElement item : waitForListElementVisible(itemLocator)) {
            String itemText = item.getText().trim();
            if (itemText.equals(expectedItem)) {
                item.click();
                // Chọn được rồi thì thoát hàm
                return;
            }
            itemTexts.add(itemText);
        }
        // Duyệt hết mà không thấy thì báo lỗi, không im lặng bỏ qua
        throw new NoSuchElementException("Không có '" + expectedItem
                + "' trong dropdown. Các giá trị hiện có: " + itemTexts);
    }

    // Lấy giá trị đang chọn
    protected String getSelectedItemInCustomDropdown(String parentLocator, String... params) {
        return getElementText(parentLocator, params).trim();
    }

    // Lấy tất cả giá trị trong dropdown
    protected List<String> getAllItemsInCustomDropdown(String parentLocator, String itemLocator, String... params) {
        // Mở dropdown để các giá trị xuất hiện trong HTML
        clickToElement(parentLocator, params);
        List<String> items = getListElementText(itemLocator);
        // Click lần nữa để đóng
        clickToElement(parentLocator, params);
        return items;
    }

    // ===== Checkbox, radio =====

    // Chưa chọn thì mới click; dùng JS vì input thật bị ẩn
    protected void checkToCheckboxRadio(String locator, String... params) {
        if (!isElementSelected(locator, params)) {
            clickToElementByJS(locator, params);
        }
    }

    // Đang chọn thì mới click để bỏ chọn
    protected void uncheckToCheckbox(String locator, String... params) {
        if (isElementSelected(locator, params)) {
            clickToElementByJS(locator, params);
        }
    }

    // Kiểm tra checkbox/radio đang được chọn
    protected boolean isElementSelected(String locator, String... params) {
        return waitForElementPresence(locator, params).isSelected();
    }

    // ===== JavaScript =====

    // Click bằng JS, chỉ dùng khi click thường không được
    protected void clickToElementByJS(String locator, String... params) {
        WebElement element = waitForElementPresence(locator, params);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // Cuộn để element nằm giữa màn hình
    protected void scrollToElement(String locator, String... params) {
        WebElement element = waitForElementPresence(locator, params);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    // ===== Kiểm tra bổ sung =====

    // true khi element ẩn hoặc không có; vẫn hiển thị sau SHORT_TIMEOUT thì trả false
    protected boolean isElementUndisplayed(String locator, String... params) {
        try {
            return shortWait.until(ExpectedConditions.invisibilityOfElementLocated(getByLocator(locator, params)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ===== Upload =====

    // Gửi đường dẫn file vào input type=file; nhiều file thì nối bằng \n
    protected void uploadFiles(String locator, String... fileNames) {
        List<String> filePaths = new ArrayList<>();
        for (String fileName : fileNames) {
            filePaths.add(GlobalConstants.UPLOAD_PATH + fileName);
        }
        // Input file thường bị ẩn nên chỉ chờ presence
        waitForElementPresence(locator).sendKeys(String.join("\n", filePaths));
    }

    // ===== Wait bổ sung: nhiều element =====

    // Chờ tất cả element khớp locator ẩn hoặc biến mất; không có element nào thì qua luôn
    protected boolean waitForListElementInvisible(String locator, String... params) {
        // Lấy danh sách ngay lúc gọi; element bị xóa khỏi trang cũng tính là đã ẩn
        List<WebElement> elements = driver.findElements(getByLocator(locator, params));
        return longWait.until(ExpectedConditions.invisibilityOfAllElements(elements));
    }

    // ===== Trang: dùng chung cho mọi page =====

    // Chờ tất cả icon loading biến mất
    public void waitForLoadingSpinnerInvisible() {
        waitForListElementInvisible(BasePageUI.LOADING_SPINNER);
    }

    // Lấy tiêu đề trang trên thanh trên cùng
    public String getPageHeaderText() {
        return getElementText(BasePageUI.PAGE_HEADER);
    }

    // Click một link chuyển trang rồi chờ trang mới load xong
    // Chỉ dùng cho link tải lại cả trang (sidebar, topbar, tab nhân viên): OrangeHRM tải trang mới cho mỗi module nên thẻ html cũ chắc chắn stale.
    // Không dùng cho thao tác không đổi trang (mở popup, dropdown): thẻ html không stale, sẽ chờ hết longWait rồi lỗi.
    private void clickAndWaitForPageLoad(String locator, String... params) {
        // Giữ thẻ html của trang cũ. Không dùng link vừa bấm: link trong menu con biến mất ngay khi menu đóng, lúc trang cũ vẫn còn
        WebElement oldPage = waitForElementPresence("css=html");
        clickToElement(locator, params);
        // Thẻ html cũ stale nghĩa là cả trang cũ đã bị thay, đã sang trang mới
        longWait.until(ExpectedConditions.stalenessOf(oldPage));
        // Tiêu đề hiện ra nghĩa là khung trang mới đã vẽ xong
        waitForElementVisible(BasePageUI.PAGE_HEADER);
        // Lúc này vẫn còn spinner tải dữ liệu, chờ chúng biến mất
        waitForLoadingSpinnerInvisible();
    }

    // ===== Menu =====

    // Mở menu bên trái, trả về đúng page truyền vào: openSidebarMenu("PIM", EmployeeListPageObject.class)
    public <T extends BasePage> T openSidebarMenu(String menuName, Class<T> pageClass) {
        clickAndWaitForPageLoad(BasePageUI.SIDEBAR_MENU_BY_NAME, menuName);
        return PageGenerator.getPage(pageClass, driver);
    }

    // Mở link con của tab cha trên topbar: openTopbarSubMenu("Entitlements", "Add Entitlements", AddEntitlementPageObject.class)
    public <T extends BasePage> T openTopbarSubMenu(String parentMenuName, String subMenuName, Class<T> pageClass) {
        clickToElement(BasePageUI.TOPBAR_PARENT_MENU_BY_NAME, parentMenuName);
        // Link con cũng là thẻ a trong thanh topbar nên dùng lại locator của tab thường
        clickAndWaitForPageLoad(BasePageUI.TOPBAR_MENU_BY_NAME, subMenuName);
        return PageGenerator.getPage(pageClass, driver);
    }

    // Mở tab trong trang chi tiết nhân viên: openEmployeeTab("Contact Details", ContactDetailsPageObject.class)
    public <T extends BasePage> T openEmployeeTab(String tabName, Class<T> pageClass) {
        clickAndWaitForPageLoad(BasePageUI.EMPLOYEE_TAB_BY_NAME, tabName);
        return PageGenerator.getPage(pageClass, driver);
    }

    // Mở tab trên topbar của module: openTopbarMenu("Add Employee", AddEmployeePageObject.class)
    public <T extends BasePage> T openTopbarMenu(String menuName, Class<T> pageClass) {
        clickAndWaitForPageLoad(BasePageUI.TOPBAR_MENU_BY_NAME, menuName);
        return PageGenerator.getPage(pageClass, driver);
    }

    // ===== Component: textbox =====

    // Nhập vào ô theo label, ví dụ "Employee Id"
    public void inputToTextboxByLabel(String label, String value) {
        sendKeyToElement(BasePageUI.TEXTBOX_BY_LABEL, value, label);
    }

    public String getTextboxValueByLabel(String label) {
        return getTextboxValue(BasePageUI.TEXTBOX_BY_LABEL, label);
    }

    // protected: name là thuộc tính kỹ thuật, page object bọc lại thành hàm có tên rõ
    protected void inputToTextboxByName(String name, String value) {
        sendKeyToElement(BasePageUI.TEXTBOX_BY_NAME, value, name);
    }

    protected String getTextboxValueByName(String name) {
        return getTextboxValue(BasePageUI.TEXTBOX_BY_NAME, name);
    }

    // ===== Component: dropdown =====

    // Chọn giá trị trong dropdown theo label, ví dụ ("Nationality", "Vietnamese")
    public void selectItemInDropdownByLabel(String label, String item) {
        selectItemInCustomDropdown(BasePageUI.DROPDOWN_BY_LABEL, BasePageUI.DROPDOWN_ITEM, item, label);
    }

    public String getSelectedItemInDropdownByLabel(String label) {
        return getSelectedItemInCustomDropdown(BasePageUI.DROPDOWN_BY_LABEL, label);
    }

    // ===== Component: radio =====

    // Chọn radio theo chữ bên cạnh, ví dụ "Male"
    public void checkToRadioByLabel(String label) {
        checkToCheckboxRadio(BasePageUI.RADIO_BY_LABEL, label);
    }

    public boolean isRadioSelectedByLabel(String label) {
        return isElementSelected(BasePageUI.RADIO_BY_LABEL, label);
    }

    // ===== Nút và thông báo =====

    // Bấm nút theo chữ, ví dụ "Save", "Add", "Search"
    public void clickToButtonByText(String buttonText) {
        clickToElement(BasePageUI.BUTTON_BY_TEXT, buttonText);
    }

    // Lấy nội dung toast; step so sánh với text kỳ vọng trong test data
    public String getSuccessToastMessage() {
        return getElementText(BasePageUI.SUCCESS_TOAST_MESSAGE);
    }

    // Lấy lỗi dưới ô theo label, ví dụ "Required"
    public String getFieldErrorMessageByLabel(String label) {
        return getElementText(BasePageUI.FIELD_ERROR_BY_LABEL, label);
    }

    // Lỗi dưới ô do server kiểm tra (Username "Already exists"): lúc đang gõ ô có thể hiện lỗi khác trước,
    // nên chờ đúng text rồi mới đọc
    public String getFieldErrorMessageByLabelAfterWait(String label, String expectedMessage) {
        return getElementTextAfterWait(BasePageUI.FIELD_ERROR_BY_LABEL, expectedMessage, label);
    }

    // Dùng cho text được site cập nhật sau (lỗi từ server, số dư phép): chờ tối đa SHORT_TIMEOUT cho đúng text,
    // rồi trả text đang hiện để step so sánh; không có element thì trả rỗng (không ném lỗi, step báo fail rõ ràng)
    protected String getElementTextAfterWait(String locator, String expectedText, String... params) {
        try {
            shortWait.until(ExpectedConditions.textToBe(getByLocator(locator, params), expectedText));
            // Hết giờ mà chưa đúng text: vẫn đọc text hiện tại để báo lỗi
        } catch (TimeoutException e) {
            List<WebElement> elements = driver.findElements(getByLocator(locator, params));
            return elements.isEmpty() ? "" : elements.get(0).getText();
        }
        // Chờ thành công nghĩa là text đang hiện đúng bằng expectedText
        return expectedText;
    }

    public <T extends BasePage> T logoutToSystem(Class<T> pageClass) {
        clickToElement(BasePageUI.USER_DROPDOWN);
        clickToElement(BasePageUI.USER_DROPDOWN_LINK_BY_TEXT, "Logout");
        return PageGenerator.getPage(pageClass, driver);
    }

    // Chờ URL chứa một đoạn, ví dụ "/pim/viewPersonalDetails"
    protected void waitForUrlContains(String urlPart) {
        longWait.until(ExpectedConditions.urlContains(urlPart));
    }

    // Kiểm tra URL chứa một đoạn, chờ tối đa LONG_TIMEOUT vì trang có thể đang chuyển; chỉ trả true/false cho step so sánh
    protected boolean isUrlContains(String urlPart) {
        try {
            return longWait.until(ExpectedConditions.urlContains(urlPart));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Chờ ô nhập có giá trị; dùng cho ô được trang tự điền sau khi tải dữ liệu
    protected void waitForTextboxValueNotEmpty(String locator, String... params) {
        By by = getByLocator(locator, params);
        longWait.until(webDriver -> {
            // Tìm lại element mỗi lần kiểm tra vì trang có thể vẽ lại ô nhập
            try {
                return !webDriver.findElement(by).getDomProperty("value").isEmpty();
                // Ô đang được vẽ lại: coi như chưa đạt, lần sau kiểm tiếp
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }

    // Chờ dropdown có giá trị mặc định do trang tự điền (đang rỗng thì hiện "-- Select --").
    // Chọn trước khi trang điền xong thì giá trị mặc định có thể ghi đè lên
    protected void waitForDropdownDefaultSelected(String label) {
        By by = getByLocator(BasePageUI.DROPDOWN_BY_LABEL, label);
        longWait.until(ExpectedConditions.not(ExpectedConditions.textToBe(by, "-- Select --")));
    }

    // Chờ lớp phủ loading trên form biến mất; gọi trước khi bấm nút trong form.
    // Không có lớp phủ thì qua ngay: form vừa mở phải chờ một ô trong form hiện ra trước (lớp phủ hiện cùng lúc với form)
    protected void waitForFormLoaderInvisible() {
        waitForListElementInvisible(BasePageUI.FORM_LOADER);
    }

    // Lỗi dưới ô theo name, dùng cho ô không có label
    protected String getFieldErrorMessageByName(String name) {
        return getElementText(BasePageUI.FIELD_ERROR_BY_NAME, name);
    }

    // Lấy nội dung toast thông tin, ví dụ "No Records Found"
    public String getInfoToastMessage() {
        return getElementText(BasePageUI.INFO_TOAST_MESSAGE);
    }

    // ===== Component: autocomplete =====

    // Gõ vào ô theo label rồi bấm gợi ý đúng text, ví dụ ("Employee Name", "John Smith")
    public void selectItemInAutocompleteByLabel(String label, String item) {
        sendKeyToElement(BasePageUI.TEXTBOX_BY_LABEL, item, label);
        // Gợi ý hiện sau "Searching...", clickToElement đã chờ gợi ý bấm được
        clickToElement(BasePageUI.AUTOCOMPLETE_OPTION_BY_TEXT, item);
    }

    // ===== Component: bảng =====

    // Chờ nhãn kết quả đúng text; hết LONG_TIMEOUT vẫn là text khác thì trả false.
    // Không dùng isElementDisplayed vì hàm đó chỉ chờ SHORT_TIMEOUT, site chậm sẽ fail sai
    public boolean isRecordsFoundTextDisplayed(String text) {
        try {
            waitForElementVisible(BasePageUI.RECORDS_FOUND_TEXT, text);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Chờ nhãn kết quả là một trong hai text; quá LONG_TIMEOUT mà không thấy cả hai thì ném TimeoutException
    protected void waitForRecordsFoundText(String text, String otherText) {
        longWait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(getByLocator(BasePageUI.RECORDS_FOUND_TEXT, text)),
                ExpectedConditions.visibilityOfElementLocated(getByLocator(BasePageUI.RECORDS_FOUND_TEXT, otherText))));
    }

    // Lấy text một ô theo tên cột, ví dụ ("Last Name", "1"); gọi sau khi bảng đã tải xong
    public String getTableCellTextByColumnName(String columnName, String rowIndex) {
        // Bảng vừa mở có thể vẽ dòng rỗng trước khi có dữ liệu: chờ nhãn kết quả hiện ra
        waitForElementVisible(BasePageUI.ANY_RECORDS_FOUND_TEXT);
        // Số cột đứng trước + 1 = vị trí cột (XPath đếm từ 1)
        int columnIndex = getListElementSize(BasePageUI.TABLE_HEADER_PRECEDING_BY_NAME, columnName) + 1;
        return getElementText(BasePageUI.TABLE_CELL_BY_ROW_AND_COLUMN, rowIndex, String.valueOf(columnIndex));
    }

    // ===== Component: textarea =====

    // Nhập vào ô nhiều dòng theo label, ví dụ ("Comments", "Family trip")
    public void inputToTextareaByLabel(String label, String value) {
        sendKeyToElement(BasePageUI.TEXTAREA_BY_LABEL, value, label);
    }

    // ===== Menu: kiểm tra quyền =====

    // true khi menu bên trái không có mục này (user ESS không thấy Admin, PIM)
    public boolean isSidebarMenuUndisplayed(String menuName) {
        // Chờ menu vẽ xong (mục Dashboard ai cũng có) rồi mới kiểm, tránh trả true khi menu chưa tải
        waitForElementVisible(BasePageUI.SIDEBAR_MENU_BY_NAME, "Dashboard");
        return isElementUndisplayed(BasePageUI.SIDEBAR_MENU_BY_NAME, menuName);
    }
}
