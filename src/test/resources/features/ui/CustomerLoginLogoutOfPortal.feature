@ui @MDDAP003-79-ui
Feature: Banking Platform Login and Logout

  Background:
    Given the 'Banking Platform Login' page is open

  Scenario Outline: [FE] "Log In" button is disabled until all mandatory fields are filled
    When user enters Account Name "<accountName>", Account Number "<accountNumber>", and Routing Number "<routingNumber>"
    Then the 'Log In' button should be "<buttonState>"

    Examples:
      | accountName | accountNumber               | routingNumber | buttonState |
      |             |                             |               | disabled    |
      | Nick Smith  |                             |               | disabled    |
      |             | MDINCB000000100001234567000 |               | disabled    |
      |             |                             | MD-123456123  | disabled    |
      | Nick Smith  | MDINCB000000100001234567000 |               | disabled    |
      | Nick Smith  |                             | MD-123456123  | disabled    |
      |             | MDINCB000000100001234567000 | MD-123456123  | disabled    |
      | Nick Smith  | MDINCB000000100001234567000 | MD-123456123  | enabled     |

  Scenario Outline: [FE] Validation messages for invalid input patterns
    When user enters Account Name "<accountName>", Account Number "<accountNumber>", and Routing Number "<routingNumber>"
    And user submits the 'Customer Log In' form
    Then user sees Account Name field error "<nameError>"
    And user sees Account Number field error "<numberError>"
    And user sees Routing Number field error "<routingError>"

    Examples:
      | accountName                                                                                                                                                                                                                                                      | accountNumber                        | routingNumber  | nameError                                       | numberError                                                | routingError                                        |
      | N                                                                                                                                                                                                                                                                | MDINCB000000100001234567000          | MD-123456123   | Account Name must be at least 5 characters.     |                                                            |                                                     |
      | B N                                                                                                                                                                                                                                                              | MDINCB000000100001234567000          | MD-123456123   | Account Name must be at least 5 characters.     |                                                            |                                                     |
      | B   N                                                                                                                                                                                                                                                            | MDINCB000000100001234567000          | MD-123456123   | Invalid or incomplete information. ex: John Doe |                                                            |                                                     |
      | Nn M                                                                                                                                                                                                                                                             | MDINCB000000100001234567000          | MD-123456123   | Account Name must be at least 5 characters.     |                                                            |                                                     |
      | Nn  Mm                                                                                                                                                                                                                                                           | MDINCB000000100001234567000          | MD-123456123   | Invalid or incomplete information. ex: John Doe |                                                            |                                                     |
      | Ni                                                                                                                                                                                                                                                               | MDINCB000000100001234567000          | MD-123456123   | Account Name must be at least 5 characters.     |                                                            |                                                     |
      | Nick@Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-123456123   | Invalid or incomplete information. ex: John Doe |                                                            |                                                     |
      | Nick Smith                                                                                                                                                                                                                                                       | ABC123                               | MD-123456123   |                                                 | Account Number must be at least 10 characters.             |                                                     |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000000000000 | MD-123456123   |                                                 | Account Number must not exceed 27 characters.              |                                                     |
      | Nick Smith                                                                                                                                                                                                                                                       | 1234@56789                           | MD-123456123   |                                                 | Invalid or incomplete information. ex: ABCDEF1234567890000 |                                                     |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-12345       |                                                 |                                                            | Routing Number must be at least 10 characters.      |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-12345678901 |                                                 |                                                            | Routing Number must not exceed 12 characters.       |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | AB@-1234567    |                                                 |                                                            | Invalid or incomplete information. ex: AB-123456789 |
      | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  Bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb         | MDINCB000000100001234567000          | MD-123456123   | Invalid or incomplete information. ex: John Doe |                                                            |                                                     |
      | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa Bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb | MDINCB000000100001234567000          | MD-123456123   | Account Name must not exceed 255 characters.    |                                                            |                                                     |
      | Ni                                                                                                                                                                                                                                                               | ABC123                               | MD-12345       | Account Name must be at least 5 characters.     | Account Number must be at least 10 characters.             | Routing Number must be at least 10 characters.      |
      | B N                                                                                                                                                                                                                                                              | 1234@56789                           | MD-12345       | Account Name must be at least 5 characters.     | Invalid or incomplete information. ex: ABCDEF1234567890000 | Routing Number must be at least 10 characters.      |
      | Nick@Smith                                                                                                                                                                                                                                                       | ABC123                               | AB@-1234567    | Invalid or incomplete information. ex: John Doe | Account Number must be at least 10 characters.             | Invalid or incomplete information. ex: AB-123456789 |
      | Nn M                                                                                                                                                                                                                                                             | MDINCB000000100001234567000000000000 | MD-12345678901 | Account Name must be at least 5 characters.     | Account Number must not exceed 27 characters.              | Routing Number must not exceed 12 characters.       |
      | Ni                                                                                                                                                                                                                                                               | 1234@56789                           | AB@-1234567    | Account Name must be at least 5 characters.     | Invalid or incomplete information. ex: ABCDEF1234567890000 | Invalid or incomplete information. ex: AB-123456789 |
      | B   N                                                                                                                                                                                                                                                            | ABC123                               | AB@-1234567    | Invalid or incomplete information. ex: John Doe | Account Number must be at least 10 characters.             | Invalid or incomplete information. ex: AB-123456789 |
      | N                                                                                                                                                                                                                                                                | ABC123                               | MD-12345       | Account Name must be at least 5 characters.     | Account Number must be at least 10 characters.             | Routing Number must be at least 10 characters.      |
      | Ni                                                                                                                                                                                                                                                               | 1234@56789                           | AB@-123456     | Account Name must be at least 5 characters.     | Invalid or incomplete information. ex: ABCDEF1234567890000 | Invalid or incomplete information. ex: AB-123456789 |
      | B N                                                                                                                                                                                                                                                              | ABC123                               | AB@-12         | Account Name must be at least 5 characters.     | Account Number must be at least 10 characters.             | Routing Number must be at least 10 characters.      |
      | Nick@Smith                                                                                                                                                                                                                                                       | ABC123                               | AB@-12         | Invalid or incomplete information. ex: John Doe | Account Number must be at least 10 characters.             | Routing Number must be at least 10 characters.      |

  Scenario: [FE] Invalid credentials error message is displayed and cleared on refresh
    When user enters Account Name "Jane Doe", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    And user submits the 'Customer Log In' form
    Then user sees inline error "Account details are incorrect. Please try again."
    And user remains on the 'Banking Platform Login' page

    When user refreshes the page
    Then user does not see inline error on the Customer Login page
    And Account Name field is empty
    And Account Number field is empty
    And Routing Number field is empty

    When user navigates directly to the 'Welcome' page URL
    Then user is redirected to the 'Home' page

  Scenario: [FE] Logging out redirects to Login page and session is cleared
    Given user is logged in with Account Name "Nick Smith", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

  Scenario: [FE] Session cannot be restored after logout via browser refresh or reopen
    Given user is logged in with Account Name "Nick Smith", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

    When user refreshes the page
    Then user remains on the 'Home' page
    And the session is absent

  Scenario: [FE] Session cannot be restored after logout using browser Back button
    Given user is logged in with Account Name "Nick Smith", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    When user clicks the 'Log Out' button
    Then user is redirected to the 'Home' page

    When user presses the browser 'Back' button
    Then user is redirected to the 'Blank' page

    When user navigates directly to the 'Welcome' page URL
    Then user is redirected to the 'Home' page

  Scenario: [FE] Successful log in with valid credentials
    When user enters Account Name "Nick Smith", Account Number "MDINCB000000100001234567000", and Routing Number "MD-123456123"
    And user submits the 'Customer Log In' form
    Then user is redirected to the 'Welcome' page
