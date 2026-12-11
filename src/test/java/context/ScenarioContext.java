package context;

import org.testng.asserts.SoftAssert;

import java.util.HashMap;
import java.util.Map;

/**
 * Dữ liệu dùng chung giữa các step trong một scenario.
 */
public class ScenarioContext {
    // Lưu dữ liệu theo key, ví dụ "employeeId"
    private final Map<String, Object> data = new HashMap<>();
    // Mỗi scenario một SoftAssert riêng
    private final SoftAssert softAssert = new SoftAssert();

    public void set(String key, Object value) {
        data.put(key, value);
    }

    // Truyền kiểu mong muốn để không phải ép kiểu ở step: get("id", String.class)
    public <T> T get(String key, Class<T> type) {
        // Chưa có key thì báo lỗi rõ ràng thay vì trả null
        if (!data.containsKey(key)) {
            throw new IllegalStateException("ScenarioContext chưa có dữ liệu: " + key);
        }
        return type.cast(data.get(key));
    }

    public SoftAssert getSoftAssert() {
        return softAssert;
    }

    // Kiểm tra đã lưu key chưa; hook dọn dữ liệu dùng để biết có gì cần xóa không
    public boolean contains(String key) {
        return data.containsKey(key);
    }
}