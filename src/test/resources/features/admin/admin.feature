@Admin
Feature: Admin - User management

  Background:
    Given The user is on the login page
    And The user logs in with the admin account

  # Xóa nhân viên thì user của nhân viên đó bị xóa theo, nên @cleanupEmployee dọn được cả user
  @Admin_01 @smoke @cleanupEmployee
  Scenario: Add an admin user successfully
    Given A new employee has been added
    And The user is on the Add User page
    When The user adds a new user with role "Admin", status "Enabled" and password "Test@1234"
    Then The success message should be "Successfully Saved"
    When The user searches for the user by username
    Then The search result should be "(1) Record Found"
    And The user list should show the user information

  @Admin_02 @smoke @cleanupEmployee
  Scenario: Add an ESS user and check the permissions
    Given A new employee has been added
    And A new user has been added with role "ESS", status "Enabled" and password "Test@1234"
    When The user logs out
    And The user logs in with the new employee account
    Then The page header should be "Dashboard"
    And The sidebar menu should not show "Admin"
    And The sidebar menu should not show "PIM"

  @Admin_03 @regression
  Scenario: Add a user with empty required fields
    Given The user is on the Add User page
    When The user saves the user without entering any information
    Then These fields should show the error message "Required":
      | User Role     |
      | Employee Name |
      | Status        |
      | Username      |
      | Password      |
    And The page URL should contain "/admin/saveSystemUser"

  @Admin_04 @regression @cleanupEmployee
  Scenario: Add a user with an existing username
    Given A new employee has been added
    And A new user has been added with role "ESS", status "Enabled" and password "Test@1234"
    And The user is on the Add User page
    When The user adds another user with the same username
    Then The username error message should be "Already exists"
    And The page URL should contain "/admin/saveSystemUser"

  @Admin_05 @regression @cleanupEmployee
  Scenario: Disable a user
    Given A new employee has been added
    And A new user has been added with role "ESS", status "Enabled" and password "Test@1234"
    When The user changes the user status to "Disabled"
    Then The success message should be "Successfully Updated"
    When The user logs out
    And The user tries to log in with the new employee account
    Then The login error message should be "Account disabled"

  @Admin_06 @smoke @cleanupEmployee
  Scenario: Delete a user
    Given A new employee has been added
    And A new user has been added with role "ESS", status "Enabled" and password "Test@1234"
    When The user deletes the user
    Then The success message should be "Successfully Deleted"
    When The user logs out
    And The user tries to log in with the new employee account
    Then The login error message should be "Invalid credentials"
