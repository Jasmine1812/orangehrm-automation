package utilities;

import config.ConfigReader;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tính ngày cho test Leave và đổi sang định dạng ngày của site.
 */
public final class DateHelper {
    // Định dạng lấy từ config, đổi site khác thì chỉ sửa config
    private static final DateTimeFormatter SITE_FORMAT = DateTimeFormatter.ofPattern(ConfigReader.get("date.format"));
    // Ngày lễ của site lặp lại hằng năm nên chỉ lưu tháng-ngày, ví dụ "12-25"
    private static final Set<MonthDay> HOLIDAYS = Arrays.stream(ConfigReader.get("leave.holidays").split(","))
            .map(day -> MonthDay.parse(day.trim(), DateTimeFormatter.ofPattern("MM-dd")))
            .collect(Collectors.toSet());

    private DateHelper() {
    }

    // Ngày làm việc gần nhất sau hôm nay (bỏ thứ 7, chủ nhật, ngày lễ của site); đơn nghỉ ngày tương lai mới có trạng thái Scheduled.
    // Giới hạn: chạy ngày 31/12 thì ngày tìm được sang năm sau, số dư phép ở Assign Leave (theo kỳ hiện tại) sẽ khác
    public static LocalDate getNextWorkingDay() {
        LocalDate date = LocalDate.now().plusDays(1);
        while (isDayOff(date)) {
            date = date.plusDays(1);
        }
        return date;
    }

    // Ngày không làm việc: thứ 7, chủ nhật hoặc ngày lễ
    private static boolean isDayOff(LocalDate date) {
        return date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY
                || HOLIDAYS.contains(MonthDay.from(date));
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
