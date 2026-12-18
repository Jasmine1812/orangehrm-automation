package models;

// Tài khoản đăng nhập; userRole: Admin hoặc ESS, status: Enabled hoặc Disabled
public record SystemUser(String username, String password, String userRole, String status) {
    // Tài khoản tạo từ PIM (bật "Create Login Details") luôn là ESS; Status mặc định Enabled
    public static final String ROLE_ESS = "ESS";
    public static final String STATUS_ENABLED = "Enabled";
}
