package models;

// record: class chỉ chứa dữ liệu; Java tự sinh constructor, hàm lấy giá trị firstName(), equals, toString
public record Employee(String firstName, String lastName, String employeeId) {

    // Record không sửa được giá trị: muốn đổi họ thì tạo record mới, giữ nguyên các giá trị khác
    public Employee withLastName(String newLastName) {
        return new Employee(firstName, newLastName, employeeId);
    }

    // Tên đầy đủ như ô Employee Name gợi ý: "First Last"
    public String fullName() {
        return firstName + " " + lastName;
    }
}
