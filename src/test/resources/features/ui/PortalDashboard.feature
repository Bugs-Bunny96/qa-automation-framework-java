@ui @MDDAP003-275
Feature: Dashboard Access and Display in Operational Portal
  As a System Administrator of the Operational Portal
  I want to access the Dashboard section
  So that I can view a placeholder (blank) page for Portal operations summary

  Scenario: System Administrator accesses Dashboard page from the sidebar menu
    Given the 'Portal User Login' page is open
    And user is logged in with email "admin@cor.com" and password "Cop_2025"
    When user is redirected to the 'Welcome' page
    And user sees the sidebar with menu items for SYSTEM_ADMINISTRATOR role
    When user clicks on the "Dashboard" section
    Then user is redirected to the 'Dashboard' page

  Scenario: Dashboard is not available for Bank Operator
    Given the 'Portal User Login' page is open
    And user is logged in with email "bank@cor.com" and password "Cop_2025"
    When user is redirected to the 'Welcome' page
    And user sees the sidebar with menu items for BANK_OPERATOR role
    Then user does not see a section "Dashboard" from the sidebar menu
    When user navigates directly to the 'Dashboard' page URL
    Then user sees an access denied message

  Scenario: Dashboard is not available for Customer
    Given the 'Banking Platform Login' page is open
    And user is logged in with Account Name "Nick Smith", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    When user is redirected to the 'Welcome' page
    Then user does not see a section "Dashboard" from the sidebar menu
    When user navigates directly to the 'Dashboard' page URL
    Then user sees an access denied message
