@Login
Feature: Login

  Background:
    Given the user is on the login page

  @Login_01
  Scenario: Login successfully with the admin account
    When the user logs in with the admin account
    Then the page header should be "Dashboard"

  @Login_02
  Scenario Outline: Login unsuccessfully with <case>
    When the user logs in with username "<username>" and password "<password>"
    Then the login error message should be "Invalid credentials"

    Examples:
      | case           | username      | password      |
      | wrong username | WrongUser_123 | admin123      |
      | wrong password | Admin         | WrongPass_123 |

  @Login_03
  Scenario: Login unsuccessfully with empty fields
    When the user logs in with username "" and password ""
    Then the username and password error messages should be "Required"