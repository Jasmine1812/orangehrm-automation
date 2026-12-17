package utilities;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.GlobalConstants;

import java.io.File;
import java.io.IOException;

/**
 * Đọc dữ liệu test cố định từ file JSON trong src/test/resources/testData.
 */
public final class JsonHelper {
    // ObjectMapper tạo tốn công và dùng chung được nên chỉ tạo một lần
    private static final ObjectMapper mapper = new ObjectMapper();

    private JsonHelper() {
    }

    // Đọc file thành object, ví dụ readTestData("myInfo.json", PersonalDetails.class); tên khóa JSON trùng tên field
    public static <T> T readTestData(String fileName, Class<T> type) {
        try {
            return mapper.readValue(new File(GlobalConstants.TEST_DATA_PATH + fileName), type);
            // Sai đường dẫn hoặc sai cấu trúc JSON: báo rõ file nào lỗi
        } catch (IOException e) {
            throw new RuntimeException("Không đọc được file test data: " + fileName, e);
        }
    }
}
