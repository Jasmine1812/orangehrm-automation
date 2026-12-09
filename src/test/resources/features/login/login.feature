@Login
Feature: Login

  Background:
    Given The user is on the login page

  @Login_01 @smoke
  Scenario: Login successfully with the admin account
    When The user logs in with the admin account
    Then The page header should be "Dashboard"
    And The page URL should contain "/dashboard/index"

  @Login_02 @regression
  Scenario Outline: Login unsuccessfully with <case>
    When The user logs in with username "<username>" and password "<password>"
    Then The login error message should be "Invalid credentials"
    And The user should still be on the login page

    Examples:
      | case           | username      | password      |
      | wrong username | WrongUser_123 | admin123      |
      | wrong password | Admin         | WrongPass_123 |

  @Login_03 @regression
  Scenario: Login unsuccessfully with empty fields
    When The user logs in with username "" and password ""
    Then The username and password error messages should be "Required"

  @Login_04 @smoke
  Scenario: Logout successfully
    Given The user logs in with the admin account
    When The user logs out
    Then The user should be on the login page

  @Login_05 @regression
  Scenario: Access the dashboard without logging in
    When The user opens the page "/web/index.php/dashboard/index" without logging in
    Then The user should be on the login page