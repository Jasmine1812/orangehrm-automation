package models;

// Tài khoản đăng nhập; userRole: Admin hoặc ESS, status: Enabled hoặc Disabled
public record SystemUser(String username, String password, String userRole, String status) {
}
