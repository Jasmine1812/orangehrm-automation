package config;

import java.io.IOException;
import java.io.InputStream;
// Lớp có sẵn của Java, lưu các cặp key=value đọc từ file .properties
import java.util.Properties;

/**
 * Đọc cấu hình từ file config.properties.
 * Ưu tiên giá trị truyền vào lúc chạy bằng -Dkey=value, nếu không có mới lấy trong file.
 */
public class ConfigReader {

    // Tên file cấu hình, nằm trong src/main/resources
    private static final String CONFIG_FILE = "config.properties";

    // static: một bản dùng chung cho cả project; final: không gán lại sang object khác
    private static final Properties PROPERTIES = new Properties();

    // Khối static: tự chạy đúng một lần khi class ConfigReader được dùng lần đầu
    static {
        // Tìm file trên classpath (Maven tự copy src/main/resources vào classpath)
        // try (...) tự đóng file sau khi đọc xong, kể cả khi có lỗi
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {

            // Không tìm thấy file thì dừng ngay, báo lỗi rõ ràng
            if (input == null) {
                throw new RuntimeException("Không tìm thấy file " + CONFIG_FILE + " trong classpath");
            }

            // Đọc toàn bộ các dòng key=value trong file vào PROPERTIES
            PROPERTIES.load(input);

            // File có nhưng đọc lỗi thì báo lỗi kèm nguyên nhân gốc (e)
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc file " + CONFIG_FILE, e);
        }
    }

    // Constructor private: không cho tạo object bằng new ConfigReader()
    // Mọi hàm đều static nên gọi thẳng ConfigReader.get("url")
    private ConfigReader() {
    }

    /**
     * Lấy giá trị theo key, dạng chuỗi.
     * Thứ tự ưu tiên: -Dkey=value khi chạy, sau đó mới đến giá trị trong config.properties.
     */
    public static String get(String key) {
        // Có -Dkey thì lấy giá trị đó, không có thì lấy giá trị trong file
        String value = System.getProperty(key, PROPERTIES.getProperty(key));

        // Không có ở cả hai nơi, hoặc để trống, thì báo lỗi ngay để dễ tìm nguyên nhân
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Thiếu key trong " + CONFIG_FILE + ": " + key);
        }

        // trim() bỏ khoảng trắng thừa ở đầu và cuối, ví dụ "chrome " thành "chrome"
        return value.trim();
    }

    /**
     * Lấy giá trị theo key nhưng KHÔNG bắt buộc phải có.
     * Thiếu key hoặc để trống thì trả về null thay vì báo lỗi (dùng cho cấu hình tùy chọn như firefox.binary).
     */
    public static String getOptional(String key) {
        // Cùng thứ tự ưu tiên với get(): -Dkey trước, rồi đến file
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        // Không có hoặc rỗng thì coi như không cấu hình
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * Lấy giá trị theo key và chuyển sang số nguyên, ví dụ "15" thành 15.
     */
    public static int getInt(String key) {
        // Gọi lại get() để vẫn ưu tiên -D và vẫn báo lỗi khi thiếu key
        String value = get(key);

        try {
            // Chuyển chuỗi thành số
            return Integer.parseInt(value);
            // Giá trị không phải số (ví dụ "abc") thì báo lỗi rõ key nào sai
        } catch (NumberFormatException e) {
            throw new RuntimeException("Giá trị của key '" + key + "' không phải số: " + value, e);
        }
    }

    /**
     * Lấy giá trị theo key và chuyển sang true/false, ví dụ "true" thành true.
     */
    public static boolean getBoolean(String key) {
        // Chỉ "true" (không phân biệt hoa thường) mới thành true; mọi giá trị khác đều là false
        return Boolean.parseBoolean(get(key));
    }
}