package models;

// Đơn nghỉ phép; ngày đã đổi sang định dạng của site (yyyy-dd-mm)
public record LeaveRequest(String leaveType, String fromDate, String toDate, String comment) {
    // Trạng thái đơn vừa nộp, cố định theo site (chữ trong ô "Show Leave with Status")
    public static final String STATUS_PENDING_APPROVAL = "Pending Approval";
}
