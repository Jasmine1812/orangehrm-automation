@Leave
Feature: Leave - Entitlement, assign, apply and approve

  Background:
    Given The user is on the login page
    And The user logs in with the admin account

  @Leave_01 @smoke @cleanupEmployee
  Scenario: Add a leave entitlement
    Given A new employee has been added
    When The user adds "10" days of "CAN - Personal" leave entitlement for the employee
    Then The success message should be "Successfully Saved"
    And The entitlement list should show "10" days of "CAN - Personal" leave

  @Leave_02 @smoke @cleanupEmployee
  Scenario: Assign leave to an employee with enough balance
    Given A new employee has been added
    And The employee has been given "10" days of "CAN - Personal" leave
    And The user is on the Assign Leave page
    When The user selects the employee and the leave type "CAN - Personal"
    Then The leave balance should be "10.00 Day(s)"
    When The user assigns one working day of "CAN - Personal" leave
    Then The success message should be "Successfully Saved"
    When The user searches the leave list for the employee with status "Scheduled"
    Then The leave status should be "Scheduled (1.00)"

  @Leave_03 @regression
  Scenario: Assign leave with the to date before the from date
    Given The user is on the Assign Leave page
    When The user enters a to date before the from date
    Then The to date error message should be "To date should be after from date"

  @Leave_04 @smoke @cleanupEmployee
  Scenario: An ESS employee applies for leave
    Given A new employee with a login account has been added with password "Test@1234"
    And The employee has been given "10" days of "CAN - Personal" leave
    When The user logs out
    And The user logs in with the new employee account
    And The user applies for one working day of "CAN - Personal" leave
    Then The success message should be "Successfully Saved"
    And My leave list should show the leave with status "Pending Approval (1.00)"

  @Leave_05 @regression @cleanupEmployee
  Scenario: An ESS employee without leave balance opens the Apply page
    Given A new employee with a login account has been added with password "Test@1234"
    When The user logs out
    And The user logs in with the new employee account
    And The user opens the Apply Leave page
    Then The apply leave message should be "No Leave Types with Leave Balance"

  @Leave_06 @smoke @cleanupEmployee
  Scenario: The admin approves a leave request
    Given A new employee with a login account has been added with password "Test@1234"
    And The employee has been given "10" days of "CAN - Personal" leave
    And The employee has applied for one working day of "CAN - Personal" leave
    When The user approves the leave of the employee
    Then The success message should be "Successfully Updated"
    When The user searches the leave list for the employee with status "Scheduled"
    Then The leave status should be "Scheduled (1.00)"

  @Leave_07 @regression @cleanupEmployee
  Scenario: The admin rejects a leave request
    Given A new employee with a login account has been added with password "Test@1234"
    And The employee has been given "10" days of "CAN - Personal" leave
    And The employee has applied for one working day of "CAN - Personal" leave
    When The user rejects the leave of the employee
    Then The success message should be "Successfully Updated"
    When The user searches the leave list for the employee with status "Rejected"
    Then The leave status should be "Rejected (1.00)"
    # Đơn bị từ chối thì không trừ số dư
    Given The user is on the Assign Leave page
    When The user selects the employee and the leave type "CAN - Personal"
    Then The leave balance should be "10.00 Day(s)"
