package utilities;

import config.ConfigReader;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tính ngày cho test Leave và đổi sang định dạng ngày của site.
 */
public final class DateHelper {
    // Định dạng lấy từ config, đổi site khác thì chỉ sửa config
    private static final DateTimeFormatter SITE_FORMAT = DateTimeFormatter.ofPattern(ConfigReader.get("date.format"));

    private DateHelper() {
    }

    // Ngày làm việc gần nhất sau hôm nay (bỏ thứ 7, chủ nhật); đơn nghỉ ngày tương lai mới có trạng thái Scheduled.
    // Chưa bỏ qua ngày lễ của site (25/12, 26/12, 28/12...): chạy sát ngày lễ có thể fail
    public static LocalDate getNextWorkingDay() {
        LocalDate date = LocalDate.now().plusDays(1);
        while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        return date;
    }

    // Đổi ngày sang chuỗi theo định dạng của site, ví dụ 2026-18-12
    public static String toSiteFormat(LocalDate date) {
        return date.format(SITE_FORMAT);
    }

    // Kỳ phép chứa ngày đó, đúng chữ trong dropdown Leave Period: "2026-01-01 - 2026-31-12".
    // Site demo đặt kỳ phép theo năm dương lịch (Leave > Configure > Leave Period)
    public static String getLeavePeriod(LocalDate date) {
        LocalDate firstDay = date.withDayOfYear(1);
        LocalDate lastDay = date.withMonth(12).withDayOfMonth(31);
        return toSiteFormat(firstDay) + " - " + toSiteFormat(lastDay);
    }
}
