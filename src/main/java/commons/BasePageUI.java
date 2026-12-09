package commons;

/**
 * Locator dùng chung cho mọi trang: menu, tiêu đề, loading, component theo label/name.
 */
public final class BasePageUI {
    // Tiêu đề trang trên thanh trên cùng (Dashboard, PIM, Admin...)
    public static final String PAGE_HEADER = "xpath=//*[contains(@class,'oxd-topbar-header-breadcrumb-module')]";
    // Icon loading; một trang có thể có nhiều cái (Dashboard có 6)
    public static final String LOADING_SPINNER = "css=.oxd-loading-spinner";

    // ===== Menu =====
    // Menu bên trái; %s là tên menu: PIM, Admin, Leave, My Info
    public static final String SIDEBAR_MENU_BY_NAME = "xpath=//ul[@class='oxd-main-menu']//span[text()='%s']";
    // Tab trên thanh topbar của từng module; %s là tên tab: Add Employee, Employee List
    public static final String TOPBAR_MENU_BY_NAME = "xpath=//nav[@aria-label='Topbar Menu']//a[normalize-space()='%s']";

    // ===== Component theo label =====
    // Ô nhập (cả ô ngày) nằm cùng nhóm với label
    public static final String TEXTBOX_BY_LABEL = "xpath=//label[text()='%s']/parent::div/following-sibling::div//input";
    // Ô nhập theo thuộc tính name, dùng cho ô không có label (First Name, Last Name ở Add Employee)
    public static final String TEXTBOX_BY_NAME = "css=input[name='%s']";
    // Khung dropdown (div, không phải thẻ select); getText trả về giá trị đang chọn
    public static final String DROPDOWN_BY_LABEL = "xpath=//label[text()='%s']/parent::div/following-sibling::div//div[contains(@class,'oxd-select-text-input')]";
    // Các lựa chọn của dropdown đang mở, gồm cả "-- Select --"
    public static final String DROPDOWN_ITEM = "css=div[role='listbox'] div[role='option']";
    // Input radio nằm trong label; input bị ẩn nên phải click bằng JS
    public static final String RADIO_BY_LABEL = "xpath=//label[normalize-space()='%s']/input";
    // Thông báo lỗi dưới ô (ví dụ "Required")
    public static final String FIELD_ERROR_BY_LABEL = "xpath=//label[text()='%s']/ancestor::div[contains(@class,'oxd-input-group')]/span";

    // ===== Nút và thông báo =====
    // Nút theo chữ trên nút; trang có nhiều nút cùng chữ (My Info có 2 nút Save) thì sẽ lấy nút đầu tiên
    public static final String BUTTON_BY_TEXT = "xpath=//button[normalize-space()='%s']";
    // Nội dung toast thành công, ví dụ "Successfully Saved"
    public static final String SUCCESS_TOAST_MESSAGE = "css=.oxd-toast--success .oxd-text--toast-message";

    // ===== Menu user (góc phải trên) =====
    // Icon mũi tên cạnh tên user ở góc phải trên; bấm vào thì mở menu user
    public static final String USER_DROPDOWN = "xpath=//div[@class='oxd-topbar-header']//i[contains(@class,'oxd-userdropdown-icon')]";
    // Mục trong menu user; %s là chữ của mục: About, Support, Change Password, Logout
    public static final String USER_DROPDOWN_LINK_BY_TEXT = "xpath=//a[@class='oxd-userdropdown-link' and text()='%s']";

    private BasePageUI() {
    }
}