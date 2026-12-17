package models;

// Đơn nghỉ phép; ngày đã đổi sang định dạng của site (yyyy-dd-mm)
public record LeaveRequest(String leaveType, String fromDate, String toDate, String comment) {
}
