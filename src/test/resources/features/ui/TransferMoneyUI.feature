@ui @MDDAP003-80-ui
Feature: Transfer Money - Initiate Payment

  Background:
    Given the 'Banking Platform Login' page is open
    When user enters Account Name "Adam Ross", Account Number "VCBANK123456789", and Routing Number "VC-123456789"
    And user submits the 'Customer Log In' form
    Then user is redirected to the 'Welcome' page
    And user sees the sidebar with menu items for CUSTOMER role

  Scenario: Display of Transfer Money screen
    When user clicks the 'Transfer Money' section
    And user is redirected to the 'Transfer Money' page
    And user sees the title 'Initiate Payment' on 'Transfer Money' page
    And payer details are displayed as read-only

    And the form 'Initiate Payment' contains fields:
      | Payee Name *           |
      | Payee Account Number * |
      | Payee Routing Number * |
      | Amount *               |

    And the following watermarks are shown on 'Initiate Payment' form:
      | Payee Name           | ex. John Smith              |
      | Payee Account Number | MDINCB000000000001234567000 |
      | Payee Routing Number | MD-123456789                |
      | Amount               | 0.00                        |
    And the 'Submit Transfer' button should be "disabled"
    And the 'Cancel' button should be enabled

  Scenario Outline: Payee Name field validation - invalid values
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | <payeeName> |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | EN-20777213 |
      | Amount               | 100.10      |
    Then field "Payee Name" shows error "<expectedError>" on the 'Initiate Payment' form:

    Examples:
      | №  | payeeName                           | expectedError                                                                                    |
      | 1  |                                     | Payee Account Name is mandatory.                                                                 |
      | 2  | <SPACE>                             | Payee Account Name must be at least 5 characters.                                                |
      | 3  | <SPACE><SPACE><SPACE><SPACE><SPACE> | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 4  | John                                | Payee Account Name must be at least 5 characters.                                                |
      | 5  | Jonathan                            | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 6  | Jöhn Smith                          | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 7  | Йон Смит                            | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 8  | John_Smith                          | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 9  | John-Smith                          | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 10 | John1 Smith                         | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 11 | <SPACE>John Smith                   | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 12 | John Smith<SPACE>                   | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 13 | John<SPACE><SPACE>Smith             | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |
      | 14 | John Adam Smith                     | Payee Account Name must contain only latin letters, separated by a single space. Ex: John Smith. |

  Scenario Outline: Payee Account Number validation - invalid values
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson          |
      | Payee Account Number | <payeeAccountNumber> |
      | Payee Routing Number | EN-20777213          |
      | Amount               | 100.10               |
    Then field "Payee Account Number" shows error "<expectedError>" on the 'Initiate Payment' form:

    Examples:
      | №  | payeeAccountNumber                | expectedError                                                                                                                             |
      | 1  | MDINC0001                         | Payee Account Number must be at least 10 characters.                                                                                      |
      | 2  | MDINCB0000000000012345670000      | Payee Account Number must not exceed 27 characters.                                                                                       |
      | 3  | MDINB00001                        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 4  | MD1NCB00000000001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 5  | 0000000000                        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 6  | MDINCB123                         | Payee Account Number must be at least 10 characters.                                                                                      |
      | 7  | MDINCB000000000001234567000123    | Payee Account Number must not exceed 27 characters.                                                                                       |
      | 8  | MDINCB00000<SPACE>00001234567000  | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 9  | <SPACE>MDINCB00000000001234567000 | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 10 | MDINCB00000000001234567000<SPACE> | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 11 | MDINCB00000-00001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 12 | MDINCB0000000000123456700!        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 13 | MDINCb00000000001234567000X       | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 14 | mdincb00000000001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 15 | MdInCb00000000001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 16 |                                   | Payee Account Number is mandatory.                                                                                                        |
      | 17 | <SPACE>                           | Payee Account Number must be at least 10 characters.                                                                                      |
      | 18 | <SPACE><SPACE>                    | Payee Account Number must be at least 10 characters.                                                                                      |
      | 19 | ABC123DEF0000                     | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 20 | МDINCB00000000001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |
      | 21 | MDÍNCB00000000001234567000        | Payee Account Number can only contain Latin letters and digits and. No spaces or special symbols allowed. Ex: MDINCB000000000001234567000 |

  Scenario Outline: Payee Routing Number validation - invalid values
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson          |
      | Payee Account Number | MOLDINWG56           |
      | Payee Routing Number | <payeeRoutingNumber> |
      | Amount               | 100.10               |
    Then field "Payee Routing Number" shows error "<expectedError>" on the 'Initiate Payment' form:

    Examples:
      | №  | payeeRoutingNumber | expectedError                                                                                                              |
      | 1  | A-123456789        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 2  | ABC-1234567        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 3  | AB123456789        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 4  | AB--1234567        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 5  | A-B-1234567        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 6  | AB-123456          | Payee Routing Number must be at least 10 characters.                                                                       |
      | 7  | AB-1234567890      | Payee Routing Number must not exceed 12 characters.                                                                        |
      | 8  | AB-12345A789       | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 9  | AB-12345!789       | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 10 | 001-1234567        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 11 | 12-1234567         | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 12 | A1-1234567         | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 13 | AB-1234567<SPACE>  | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 14 | AB-1234<SPACE>567  | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 15 | <SPACE>AB-1234567  | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 16 | AB<SPACE>-1234567  | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 17 | ab-1234567         | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 18 | Ab-1234567         | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 19 | AB-123456          | Payee Routing Number must be at least 10 characters.                                                                       |
      | 20 | AB-1234567890      | Payee Routing Number must not exceed 12 characters.                                                                        |
      | 21 | AB-                | Payee Routing Number must be at least 10 characters.                                                                       |
      | 22 | AB-1234567-        | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |
      | 23 | -123456789         | Invalid Payee Routing Number. It must start with two Latin letters, followed by a hyphen and 7–9 digits. Ex: MD-123456789. |

  Scenario Outline: Amount validation - invalid values
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | AB-1234567  |
      | Amount               | <amount>    |
    Then field "Amount" shows error "<expectedError>" on the 'Initiate Payment' form:

    Examples:
      | №  | amount         | expectedError                                                                       |
      | 1  |                | Amount is mandatory.                                                                |
      | 2  | <SPACE>        | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 3  | <SPACE><SPACE> | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 4  | -100           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 5  | -0.01          | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 6  | abc            | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 7  | 100abc         | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 8  | 100,50         | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 9  | 100.123        | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 10 | 100.1.2        | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 11 | 1.12.12        | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 12 | 1..12          | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 13 | .50            | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 14 | 100.           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 15 | <SPACE>100     | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 16 | 100<SPACE>     | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 17 | 1<SPACE>00     | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 18 | 1<SPACE>.12    | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 19 | 1.12<SPACE>    | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 20 | +100           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 21 | +0.50          | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 22 | 1,000.00       | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 23 | 1 000.00       | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 24 | 0.000          | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 25 | 00.123         | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 26 | 1e3            | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 27 | 1E+2           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 28 | $100           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |
      | 29 | 100$           | Invalid Amount. Enter a positive amount using up to two decimal places. Ex: 101.11. |

  Scenario: Submit Transfer button enabled only for valid form
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | AB-1234567  |
      | Amount               | 111.11      |
    Then the 'Submit Transfer' button should be "enabled"

  Scenario: CoP validation failed - no matching payee data
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | AB-1234567  |
      | Amount               | 111.11      |
    When user clicks to 'Submit Transfer' button
    And user sees the error icon
    And user sees the title "Payment Request Failed" on 'Transfer Money' page
    And user sees the message "No matching payee data found in the system. Please review your input and try again."
    And user sees the 'Review Payment Details' button

  Scenario: Returning to Transfer Money from failed CoP screen
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | AB-1234567  |
      | Amount               | 111.11      |
    When user clicks to 'Submit Transfer' button
    Then user is redirected to the 'Payment Request Failed' screen
    When user clicks the 'Review Payment Details' button
    Then user is redirected to the 'Transfer Money' page
    And user sees the previously entered data displayed in the form

  Scenario: Successful CoP validation and payment submission
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | EN-20777213 |
      | Amount               | 1112        |
    When user clicks to 'Submit Transfer' button
    And user saves transaction id from 'transactions' response
    And user sees the success icon
    And user sees the message "Your payment request has been submitted successfully"
    And user sees the back button with icon
    When user clicks the back button
    Then user is redirected to the 'Transfer Money' page
    And the transaction is saved in the database

  Scenario: Cancel button redirects to Welcome page
    Given user is on the 'Transfer Money' page
    And user enters data to 'Initiate Payment' form:
      | Payee Name           | Leon Wilson |
      | Payee Account Number | MOLDINWG56  |
      | Payee Routing Number | EN-20777213 |
      | Amount               | 211.11      |
    When user clicks the 'Cancel' button on 'Initiate Payment' form
    Then user is redirected to the 'Welcome' page