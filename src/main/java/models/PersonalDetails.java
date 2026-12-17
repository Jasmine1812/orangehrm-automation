package models;

// Thông tin cá nhân nhân viên ESS tự sửa được ở My Info (Date of Birth bị khóa với ESS nên không có ở đây)
public record PersonalDetails(String otherId, String nationality, String maritalStatus, String gender) {
}
