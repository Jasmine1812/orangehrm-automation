@MyInfo
Feature: My Info - Personal details, contact details and attachments

  Background:
    Given The user is on the login page
    And The user logs in with the admin account

  # Đăng nhập bằng user ESS do test tạo để không sửa hồ sơ dùng chung của Admin
  @MyInfo_01 @smoke @cleanupEmployee
  Scenario: Update the personal details
    Given A new employee with a login account has been added with password "Test@1234"
    And The user logs out
    And The user logs in with the new employee account
    And The user is on the My Info page
    When The user updates the personal details with data from "myInfo.json"
    Then The success message should be "Successfully Updated"
    When The user reloads the page
    Then The personal details should keep the new values

  # Lỗi kiểm ở trình duyệt nên không có gì được lưu: dùng luôn tài khoản Admin
  @MyInfo_02 @regression
  Scenario: Save the personal details with an empty first name
    Given The user is on the My Info page
    When The user saves the personal details with an empty first name
    Then The first name error message should be "Required"

  @MyInfo_03 @regression
  Scenario: Save the contact details with an invalid work email
    Given The user is on the My Info page
    When The user saves the contact details with work email "abc@"
    Then The work email error message should be "Expected format: admin@example.com"

  @MyInfo_04 @regression @cleanupEmployee
  Scenario: Add a valid attachment
    Given A new employee with a login account has been added with password "Test@1234"
    And The user logs out
    And The user logs in with the new employee account
    And The user is on the My Info page
    When The user adds the attachment "sample.pdf"
    Then The success message should be "Successfully Saved"
    And The attachment list should show the file "sample.pdf"
