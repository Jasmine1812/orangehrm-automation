package utilities;

import models.Employee;
import net.datafaker.Faker;

/**
 * Sinh dữ liệu test ngẫu nhiên bằng DataFaker.
 */
public final class DataFakerHelper {
    // Một Faker dùng chung, tạo một lần
    private static final Faker faker = new Faker();

    private DataFakerHelper() {
    }

    // Nhân viên chỉ có thông tin bắt buộc + Employee Id riêng
    public static Employee getEmployee() {
        return new Employee(lettersOnly(faker.name().firstName()), getLastName(), getEmployeeId());
    }

    // Thêm 4 chữ số: tránh trùng tên với nhân viên khác trên site demo (PIM_05 tìm theo tên)
    public static String getLastName() {
        return lettersOnly(faker.name().lastName()) + faker.number().digits(4);
    }

    // Bỏ ký tự không phải chữ cái: tên như O'Keefe có dấu ' làm hỏng XPath tìm theo tên nhân viên
    private static String lettersOnly(String name) {
        return name.replaceAll("[^A-Za-z]", "");
    }

    // Employee Id tối đa 10 ký tự: "E" + 8 số cuối của thời gian hiện tại (mili giây), không trùng giữa các lần chạy
    public static String getEmployeeId() {
        return "E" + getTimeSuffix();
    }

    // Username tối thiểu 5 ký tự, không được trùng
    public static String getUsername() {
        return "user" + getTimeSuffix();
    }

    // Câu ngắn cho ô Comment (đơn nghỉ phép, file đính kèm), chỉ cần có nội dung
    public static String getShortComment() {
        return faker.lorem().sentence(4);
    }

    private static String getTimeSuffix() {
        return String.valueOf(System.currentTimeMillis() % 100_000_000L);
    }
}
