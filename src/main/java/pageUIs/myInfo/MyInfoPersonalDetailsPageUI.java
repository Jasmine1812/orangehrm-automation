package pageUIs.myInfo;

public final class MyInfoPersonalDetailsPageUI {
    // Ô chọn file trong form Add Attachment; input bị ẩn nên chỉ gửi đường dẫn file vào
    public static final String ATTACHMENT_FILE_INPUT = "css=.orangehrm-attachment input[type='file']";
    // Nút Save của form Add Attachment; trang còn 2 nút Save khác (Personal Details, Custom Fields)
    public static final String ATTACHMENT_SAVE_BUTTON = "xpath=//div[@class='orangehrm-attachment']//button[normalize-space()='Save']";

    private MyInfoPersonalDetailsPageUI() {
    }
}
