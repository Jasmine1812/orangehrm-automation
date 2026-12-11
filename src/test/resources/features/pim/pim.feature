@PIM
Feature: PIM - Employee management

  Background:
    Given The user is on the login page
    And The user logs in with the admin account

  @PIM_01 @smoke @cleanupEmployee
  Scenario: Add an employee with required information only
    Given The user is on the Add Employee page
    When The user adds a new employee with required information
    Then The success message should be "Successfully Saved"
    And The Personal Details page should show the new employee information

  @PIM_02 @regression
  Scenario: Add an employee with empty first name and last name
    Given The user is on the Add Employee page
    When The user saves the employee without entering any information
    Then The first name and last name error messages should be "Required"
    And The page URL should contain "/pim/addEmployee"

  @PIM_03 @smoke @cleanupEmployee
  Scenario: Add an employee with login details
    Given The user is on the Add Employee page
    When The user adds a new employee with login details, password "Test@1234" and confirm password "Test@1234"
    Then The success message should be "Successfully Saved"
    And The Personal Details page should show the new employee information
    When The user logs out
    And The user logs in with the new employee account
    Then The page header should be "Dashboard"

  @PIM_04 @regression @cleanupEmployee
  Scenario: Add an employee with mismatched passwords
    Given The user is on the Add Employee page
    When The user adds a new employee with login details, password "Test@1234" and confirm password "Test@9999"
    Then The confirm password error message should be "Passwords do not match"

  @PIM_05 @smoke @cleanupEmployee
  Scenario: Search an employee by name
    Given A new employee has been added
    When The user searches for the employee by name
    Then The search result should be "(1) Record Found"
    And The employee list should show the employee information

  @PIM_06 @regression
  Scenario: Search an employee with no result
    When The user searches for a non-existent employee id
    Then The info message should be "No Records Found"
    And The search result should be "No Records Found"

  @PIM_07 @smoke @cleanupEmployee
  Scenario: Update the employee last name
    Given A new employee has been added
    When The user changes the employee last name
    Then The success message should be "Successfully Updated"
    When The user searches for the employee by employee id
    Then The search result should be "(1) Record Found"
    And The employee list should show the employee information

  @PIM_08 @smoke @cleanupEmployee
  Scenario: Delete an employee
    Given A new employee has been added
    When The user deletes the employee
    Then The success message should be "Successfully Deleted"
    When The user searches for the employee by employee id
    Then The info message should be "No Records Found"
