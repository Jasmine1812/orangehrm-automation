package commons;

import config.ConfigReader;

// File.separator là dấu / hoặc \ tùy hệ điều hành
import java.io.File;

/**
 * Các hằng số dùng chung cho cả framework: thời gian chờ và đường dẫn.
 * Không để url hay tài khoản ở đây, những giá trị đó nằm trong config.properties.
 */
// final: không cho class khác kế thừa
public final class GlobalConstants {

    // Thời gian chờ ngắn (giây), đọc từ config một lần, ghi đè được bằng -Dtimeout.short=3
    public static final int SHORT_TIMEOUT = ConfigReader.getInt("timeout.short");

    // Thời gian chờ dài (giây), ghi đè được bằng -Dtimeout.long=30
    public static final int LONG_TIMEOUT = ConfigReader.getInt("timeout.long");

    // Thư mục đang chạy test; chạy bằng Maven hoặc IntelliJ thì thường là thư mục gốc project
    public static final String PROJECT_PATH = System.getProperty("user.dir");

    // Thư mục chứa file để upload
    public static final String UPLOAD_PATH = PROJECT_PATH + File.separator + "src" + File.separator + "test"
            + File.separator + "resources" + File.separator + "uploadFiles" + File.separator;

    // Thư mục chứa file JSON dữ liệu test cố định
    public static final String TEST_DATA_PATH = PROJECT_PATH + File.separator + "src" + File.separator + "test"
            + File.separator + "resources" + File.separator + "testData" + File.separator;

    // Constructor private: chỉ dùng hằng static, không tạo object
    private GlobalConstants() {
    }
}
