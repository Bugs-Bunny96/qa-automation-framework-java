@ui @MDDAP003-5-ui
Feature: Portal authentication (login / logout)

  Background:
    Given the 'Portal User Login' page is open

  Scenario Outline: [FE] "Log In" button is disabled until all mandatory fields are filled
    When user enters Email "<email>" and Password "<password>"
    Then the 'Log In' button should be disabled

    Examples:
      | email         | password |
      |               |          |
      | admin@cor.com |          |
      |               | Cop_2025 |

  Scenario: [FE] "Log In" button is enabled when all mandatory fields are filled
    When user enters Email "admin@cor.com" and Password "Cop_2025"
    Then the 'Log In' button should be enabled

  Scenario: [FE] Successful login redirects to "Welcome page"
    When user enters Email "admin@cor.com" and Password "Cop_2025"
    And user submits the 'Log In' form
    Then user is redirected to the 'Welcome' page
    And user sees the title "Welcome to the Operational Portal"
    And user sees the sidebar with menu items for SYSTEM_ADMINISTRATOR role
    And user sees the 'Log Out' button with icon

  Scenario: [FE] Logging out redirects immediately to Home page
    Given user is logged in with email "admin@cor.com " and password "Cop_2025"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

  Scenario Outline: [FE] Error message for invalid credentials is displayed; error & inputs are cleared on refresh
    When user enters Email "<email>" and Password "<password>"
    And user submits the 'Log In' form
    Then user sees inline error "Email and/or password is incorrect." in red
    And user remains on the 'Portal User Login' page

    When user refreshes the page
    Then user does not see inline error
    And the Email field is empty
    And the Password field is empty

    When user navigates directly to the 'Welcome' page URL
    Then user is redirected to the 'Home' page

    Examples:
      | email            | password  |
      | user@example.com | Cop_2025  |
      | admin@cor.com    | test12345 |
      | user@example.com | test12345 |

  Scenario: [FE] Session cannot be restored after logout
    Given user is logged in with email "admin@cor.com " and password "Cop_2025"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

    When user refreshes the page
    Then user remains on the 'Home' page
    And the session is absent

#TODO
#    When user opens a new browser session
#    And user navigates directly to the 'Welcome' page URL
#    Then the session is not restored
#    And the user is redirected to the 'Home' page

  Scenario: [FE] Session cannot be restored after logout using browser Back button
    Given user is logged in with email "admin@cor.com " and password "Cop_2025"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

    When user presses the browser 'Back' button
    Then user is redirected to the 'Blank' page

    When user navigates directly to the 'Welcome' page URL
    Then user is redirected to the 'Home' page

#TODO
#    When user opens a new browser session
#    And user navigates directly to the 'Welcome' page URL
#    Then the session is not restored
#    And the user is redirected to the 'Home' page

  Scenario Outline: [FE] Users menu visibility by role & direct URL access restriction
    Given user is logged in with email "<email>" and password "<password>"
    And user sees the role as "<displayRole>"
    And the 'Users' section is "<visibility>" for the user
    And direct URL access to 'Users' page is allowed
    And direct URL access to 'Add new user' page is allowed

    Examples:
      | email         | password | displayRole          | visibility |
      | admin@cor.com | Cop_2025 | System Administrator | true       |

  Scenario Outline: [FE] Users menu visibility by role & direct URL access restriction
    Given user is logged in with email "<email>" and password "<password>"
    And user sees the role as "<displayRole>"
    And the 'Users' section is "<visibility>" for the user
    And direct URL access to 'Users' page is blocked
    And direct URL access to 'Add new user' page is blocked

    Examples:
      | email        | password | displayRole   | visibility |
      | bank@cor.com | Cop_2025 | Bank Operator | false      |

  Scenario Outline: [FE] Validate Welcome page layout
    Given user is logged in with email "<email>" and password "<password>"
    Then user is redirected to the 'Welcome' page
    And user sees the title "Welcome to the Operational Portal"
    And user sees the sidebar with menu items for <role> role
    And user sees the 'Log Out' button with icon
    And user sees the username as "<expectedUsername>"
    And user sees the role as "<displayRole>"

    Examples:
      | email         | password | role                 | expectedUsername     | displayRole          |
      | admin@cor.com | Cop_2025 | SYSTEM_ADMINISTRATOR | System Administrator | System Administrator |
      | bank@cor.com  | Cop_2025 | BANK_OPERATOR        | Bank Operator        | Bank Operator        |