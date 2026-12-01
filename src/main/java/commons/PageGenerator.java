package commons;

import org.openqa.selenium.WebDriver;

/**
 * Tạo page object từ class, thay cho việc viết một hàm getXxxPage cho từng page.
 */
// final: không cho class khác kế thừa
public final class PageGenerator {

    // Constructor private: chỉ gọi hàm static, không tạo object
    private PageGenerator() {
    }

    // <T extends BasePage>: T là page bất kỳ kế thừa BasePage, truyền class nào thì nhận về đúng kiểu đó
    public static <T extends BasePage> T getPage(Class<T> pageClass, WebDriver driver) {
        try {
            // Tìm constructor public nhận WebDriver rồi gọi nó, tương đương new LoginPageObject(driver)
            return pageClass.getConstructor(WebDriver.class).newInstance(driver);
            // Lỗi chung của Reflection: thiếu constructor, constructor không public, class abstract...
        } catch (ReflectiveOperationException e) {
            // Báo rõ page nào lỗi; truyền e để giữ nguyên nhân gốc trong stack trace
            throw new RuntimeException("Không tạo được page " + pageClass.getSimpleName()
                    + ". Kiểm tra constructor public nhận WebDriver.", e);
        }
    }
}
