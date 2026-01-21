@ui
Feature: Role selection on the Home Page

  Background:
    Given user enters the Home page

  Scenario: user sees the role selection UI
    Then user sees the prompt "Please choose your Role"
    And user sees the Customer button labeled as "Customer"
    And user sees the Portal User button labeled as "Portal User"
    And user sees the Confirm button labeled as "Confirm"

  Scenario: user presses "Customer" and is redirected to the Customer Login Page
    When user presses the 'Customer' button
    And user presses the 'Confirm' button
    Then user is redirected to the Customer Login Page
    And user sees the title "Banking Platform" on Customer Page
    And user sees the prompt "Banking that's always by your side" on Customer Login Page
    And user sees the input field labeled as "Account Name" with placeholder "Enter your Account Name" on Customer Login Page
    And user sees the input field labeled as "Account Number" with placeholder "Enter your Account Number" on Customer Login Page
    And user sees the input field labeled as "Routing Number" with placeholder "Enter your Routing Number" on Customer Login Page
    And user sees the banking image on Customer Login Page
    And user sees the Log in button labeled as "Log In" on Customer Login Page

  Scenario: user presses "Portal User" and is redirected to the Operational Portal User Login Page
    When user presses the 'Portal User' button
    And user presses the 'Confirm' button
    Then user is redirected to the Operational Portal User Login Page
    And user sees the title "Operation Portal" on Operational Portal User Login Page
    And user sees the prompt "All your monitoring needs aggregated intuitively in one cohesive portal" on Operational Portal User Login Page
    And user sees the input field labeled as "Email" with placeholder "Enter your email" on Operational Portal User Login Page
    And user sees the input field labeled as "Password" with placeholder "Enter your password" on Operational Portal User Login Page
    And user sees the banking image on Operational Portal User Login Page
    And user sees the Log in button labeled as "Log In" on Operational Portal User Login Page
