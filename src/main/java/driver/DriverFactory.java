package driver;

// Đọc browser, headless từ config.properties hoặc -D
import config.ConfigReader;
// Log4j2: LogManager tạo logger, Logger dùng để ghi log
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
// Interface chung cho mọi loại trình duyệt
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

// Dùng cho phần cài đặt (prefs) của Chrome/Edge
import java.util.HashMap;
import java.util.Map;

/**
 * Tạo và quản lý WebDriver theo Factory pattern.
 * Mỗi luồng (thread) giữ một driver riêng trong ThreadLocal, sẵn sàng cho chạy song song.
 */
public class DriverFactory {

    // Mỗi class một logger, tên logger = tên class (hiện ở %c{1} trong pattern log4j2.xml)
    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal: mỗi luồng chạy test có một ô nhớ riêng, driver của luồng này không đè lên luồng khác
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    // Kích thước cửa sổ khi chạy headless (headless không maximize được)
    private static final String WINDOW_SIZE = "--window-size=1920,1080";

    // Constructor private: chỉ gọi hàm static, không tạo object
    private DriverFactory() {
    }

    /**
     * Mở trình duyệt theo cấu hình, lưu vào ThreadLocal và trả về driver.
     */
    public static WebDriver initDriver() {
        // Lấy tên trình duyệt, ví dụ "chrome" (có thể ghi đè bằng -Dbrowser=firefox)
        String browserName = ConfigReader.get("browser");
        // Lấy chế độ chạy ẩn true/false
        boolean headless = ConfigReader.getBoolean("headless");

        // Chuyển chuỗi "chrome" thành BrowserList.CHROME
        BrowserList browser = toBrowserList(browserName);

        // Switch expression (Java 14+): mỗi case trả về một driver tương ứng
        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(createChromeOptions(headless));
            case FIREFOX -> new FirefoxDriver(createFirefoxOptions(headless));
            case EDGE -> new EdgeDriver(createEdgeOptions(headless));
        };

        // Chạy có giao diện thì phóng to cửa sổ; headless đã set kích thước qua tham số
        if (!headless) {
            driver.manage().window().maximize();
        }

        // {} là chỗ điền tham số, Log4j tự ghép chuỗi, không cần dùng dấu +
        log.info("Mở trình duyệt {} (headless = {})", browser, headless);

        // Lưu driver vào ô nhớ của luồng hiện tại
        DRIVER.set(driver);
        return driver;
    }

    /**
     * Lấy driver của luồng hiện tại. Báo lỗi nếu chưa gọi initDriver().
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        // Chưa mở trình duyệt mà đã gọi getDriver() thì báo lỗi rõ ràng thay vì NullPointerException
        if (driver == null) {
            throw new IllegalStateException("Driver chưa được khởi tạo. Hãy gọi DriverFactory.initDriver() trước.");
        }
        return driver;
    }

    /**
     * Đóng trình duyệt của luồng hiện tại và xóa khỏi ThreadLocal.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        // Chỉ đóng khi đã có driver
        if (driver != null) {
            try {
                // quit() đóng tất cả cửa sổ và kết thúc phiên làm việc của driver
                driver.quit();
            } finally {
                // Luôn xóa khỏi ThreadLocal, kể cả khi quit() lỗi, tránh rò rỉ bộ nhớ
                DRIVER.remove();
            }
        }
    }

    /**
     * Kill các tiến trình driver còn sót lại (khi test bị dừng giữa chừng).
     * Chỉ gọi một lần ở cuối cùng (@AfterAll), không gọi sau từng scenario vì sẽ kill nhầm driver của luồng khác.
     */
    public static void killDriverProcesses() {
        // Tên tiến trình driver của 3 trình duyệt
        String[] driverNames = {"chromedriver", "geckodriver", "msedgedriver"};
        // Kiểm tra hệ điều hành đang chạy
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        for (String name : driverNames) {
            try {
                // Windows dùng taskkill, Linux/Mac dùng pkill
                ProcessBuilder builder = isWindows
                        ? new ProcessBuilder("taskkill", "/F", "/IM", name + ".exe", "/T")
                        // -x: chỉ kill tiến trình có tên trùng khớp hoàn toàn, không kill nhầm lệnh khác có nhắc tên driver
                        : new ProcessBuilder("pkill", "-x", name);
                // Chạy lệnh và chờ chạy xong
                builder.start().waitFor();
            } catch (Exception e) {
                // Không có tiến trình nào để kill thì bỏ qua, không làm fail test
                // warn: có vấn đề nhưng không làm fail test
                log.warn("Không kill được {}: {}", name, e.getMessage());
            }
        }
    }

    // Chuyển tên trình duyệt sang enum; tên sai thì báo lỗi liệt kê các tên hợp lệ
    private static BrowserList toBrowserList(String browserName) {
        try {
            // valueOf cần chữ in hoa: "chrome" thành "CHROME"
            return BrowserList.valueOf(browserName.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trình duyệt không hỗ trợ: " + browserName
                    + ". Chỉ dùng: chrome, firefox, edge", e);
        }
    }

    // Tùy chọn cho Chrome
    private static ChromeOptions createChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        // Tắt trình quản lý mật khẩu và cảnh báo "mật khẩu bị lộ" (admin123 sẽ bị Chrome cảnh báo, popup che màn hình)
        options.setExperimentalOption("prefs", passwordManagerOffPrefs());
        // Bỏ màn hình chọn công cụ tìm kiếm hiện ở lần mở đầu
        options.addArguments("--disable-search-engine-choice-screen");
        if (headless) {
            // Chế độ headless mới của Chrome, hiển thị giống chạy thật hơn bản cũ
            options.addArguments("--headless=new", WINDOW_SIZE);
        }
        return options;
    }

    // Tùy chọn cho Edge (Edge dùng nhân Chromium nên tham số giống Chrome)
    private static EdgeOptions createEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        // Tắt trình quản lý mật khẩu giống Chrome
        options.setExperimentalOption("prefs", passwordManagerOffPrefs());
        if (headless) {
            options.addArguments("--headless=new", WINDOW_SIZE);
        }
        return options;
    }

    // Tùy chọn cho Firefox
    private static FirefoxOptions createFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        // Có cấu hình firefox.binary thì chỉ rõ file Firefox thật (cần cho Firefox snap trên Ubuntu)
        String firefoxBinary = ConfigReader.getOptional("firefox.binary");
        if (firefoxBinary != null) {
            options.setBinary(firefoxBinary);
        }
        // Không hỏi lưu mật khẩu
        options.addPreference("signon.rememberSignons", false);
        if (headless) {
            // Firefox đặt headless và kích thước cửa sổ bằng tham số riêng
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }

    // Cài đặt tắt lưu mật khẩu dùng chung cho Chrome và Edge
    private static Map<String, Object> passwordManagerOffPrefs() {
        Map<String, Object> prefs = new HashMap<>();
        // Không hiện popup "Lưu mật khẩu?"
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        // Không hiện cảnh báo "Mật khẩu này đã bị lộ"
        prefs.put("profile.password_manager_leak_detection", false);
        return prefs;
    }

}