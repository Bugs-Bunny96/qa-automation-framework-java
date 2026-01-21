@ui @MDDAP003-4-ui
Feature: Users

  Background:
    Given the 'Portal User Login' page is open
    When user is logged in with email "admin@cor.com " and password "Cop_2025"
    And user is redirected to the 'Welcome' page
    And user sees the role as "System Administrator"
    And the 'Users' section is "true" for the user

  Scenario: [FE] Open Users page
    When user clicks the 'Users' section
    Then user is redirected to the 'Users' page
    And  user sees the 'Add User' button

  Scenario: [FE] Mandatory fields show errors when submitting an empty form
    Given user is on the 'Users' page
    When user clicks the 'Add User' button
    Then user is redirected to the 'Add New User' page
    And user sees the 'Add New User' form
    When user clicks the 'Add' button
    Then the following validation errors are shown:
      | First Name      | First Name is mandatory.      |
      | Last Name       | Last Name is mandatory.       |
      | Email           | Email is mandatory.           |
      | Password        | Password is mandatory.        |
      | Repeat Password | Repeat Password is mandatory. |
      | Role            | Role is mandatory.            |
      | Bank Name       |                               |
      | Phone Number    |                               |
      | Region          |                               |

  Scenario: [FE] Open Add User form and verify fields & watermarks
    Given user is on the 'Users' page
    When user clicks the 'Add User' button
    Then user is redirected to the 'Add New User' page
    And user sees the 'Add New User' form
    And user sees the title "Add new user" on the 'Add New Users' page
    And the form contains fields:
      | First Name *      |
      | Last Name *       |
      | Role *            |
      | Bank Name         |
      | Phone Number      |
      | Region            |
      | Email *           |
      | Password *        |
      | Repeat Password * |
    And the following watermarks are shown:
      | First Name   | John                    |
      | Last Name    | Doe                     |
      | Phone Number | +37366994400            |
      | Region       | Chisinau, str. Dacia, 1 |
      | Email        | user@domain.com         |
    And the Role dropdown contains exactly:
      | Bank Operator        |
      | System Administrator |
    And user sees the Add button labeled as "Add"
    And user sees the Cancel button labeled as "Cancel"

  Scenario: [FE] Bank Name is enabled only for Bank Operator
    Given user is on the 'Add New User' page
    When user selects "Bank Operator" in "Role" dropdown
    Then the 'Bank Name' field is enabled
    When user selects "System Administrator" in "Role" dropdown
    Then the 'Bank Name' field is disabled

  Scenario: [FE] Validate mandatory Role and Bank Name fields when adding user
    Given user is on the 'Add New User' page
    And user enters:
      | First Name      | Adam                 |
      | Last Name       | Doe                  |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    When user clicks the 'Add' button
    Then the following validation errors are shown:
      | Role | Role is mandatory. |
    When user selects Role "Bank Operator"
    When user clicks the 'Add' button
    Then the following validation errors are shown:
      | Bank Name | Bank Name is mandatory. |

  Scenario: [FE] Submit with Bank Operator includes bankId
    Given user is on the 'Add New User' page
    And user enters:
      | First Name      | Adam                 |
      | Last Name       | Doe                  |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    When user selects Role "Bank Operator"
    And user selects "Bank of America" in "Bank Name" dropdown
    And user clicks the 'Add' button
    Then a confirmation toast is displayed: "User has been successfully added"

  Scenario: [FE] Submit with System Administrator omits bank name
    Given user is on the 'Add New User' page
    And user enters:
      | First Name      | Adam                 |
      | Last Name       | Doe                  |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    When user selects Role "System Administrator"
    And user clicks the 'Add' button
    Then a confirmation toast is displayed: "User has been successfully added"
    And user saves id from 'user' response
    And the user is saved in the database

  Scenario: Cancel closes the form without saving
    Given user is on the 'Add New User' page
    And user enters:
      | First Name | Jon                  |
      | Last Name  | Snow                 |
      | Email      | jon.snow@example.com |
    When user clicks the 'Cancel' button
    Then user is redirected to the 'Users' page
    And the user is not saved in the database

  Scenario Outline: [FE] Successfully add a new user
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                                      |
      | Last Name       | Smith                                     |
      | Role            | <role>                                    |
      | Bank Name       | <bankName>                                |
      | Phone Number    | +37369123456                              |
      | Region          | Chisinau, str. Dacia, 1 , 249-characters. |
      | Email           | test-{uuid}@test.com                      |
      | Password        | Passw0rd                                  |
      | Repeat Password | Passw0rd                                  |
    And user clicks the 'Add' button
    And a confirmation toast is displayed: "User has been successfully added"
    And user is redirected to the 'Users' page
    Examples:
      | role                 | bankName        |
      | Bank Operator        | Bank of America |
      | System Administrator |                 |

  Scenario Outline: [FE] First Name validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | <firstName>          |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    And user clicks the 'Add' button
    Then field "First Name" shows error "<expectedError>"

    Examples:
      | №  | expectedError                                                      | firstName                                                                                                                                                                                                                                                        |
      | 1  | First Name is mandatory.                                           |                                                                                                                                                                                                                                                                  |
      | 2  | First Name must be at least 2 characters.                          | <SPACE>                                                                                                                                                                                                                                                          |
      | 3  | First Name can only contain Latin letters, hyphens and apostrophe. | <SPACE><SPACE>                                                                                                                                                                                                                                                   |
      | 4  | First Name must be at least 2 characters.                          | J                                                                                                                                                                                                                                                                |
      | 5  | First Name must be at least 2 characters.                          | -                                                                                                                                                                                                                                                                |
      | 6  | First Name can only contain Latin letters, hyphens and apostrophe. | Test<SPACE>                                                                                                                                                                                                                                                      |
      | 7  | First Name can only contain Latin letters, hyphens and apostrophe. | <SPACE>Test                                                                                                                                                                                                                                                      |
      | 8  | First Name can only contain Latin letters, hyphens and apostrophe. | Jo hn                                                                                                                                                                                                                                                            |
      | 9  | First Name can only contain Latin letters, hyphens and apostrophe. | J0hn                                                                                                                                                                                                                                                             |
      | 10 | First Name can only contain Latin letters, hyphens and apostrophe. | Test_                                                                                                                                                                                                                                                            |
      | 11 | First Name can only contain Latin letters, hyphens and apostrophe. | Jo$n                                                                                                                                                                                                                                                             |
      | 12 | First Name can only contain Latin letters, hyphens and apostrophe. | -Test                                                                                                                                                                                                                                                            |
      | 13 | First Name can only contain Latin letters, hyphens and apostrophe. | O''Connor                                                                                                                                                                                                                                                        |
      | 14 | First Name can only contain Latin letters, hyphens and apostrophe. | Test--Paul                                                                                                                                                                                                                                                       |
      | 15 | First Name can only contain Latin letters, hyphens and apostrophe. | O'-Connor                                                                                                                                                                                                                                                        |
      | 16 | First Name can only contain Latin letters, hyphens and apostrophe. | 'Test                                                                                                                                                                                                                                                            |
      | 17 | First Name can only contain Latin letters, hyphens and apostrophe. | Élodie                                                                                                                                                                                                                                                           |
      | 18 | First Name must not exceed 255 characters.                         | AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaa |
      | 19 | First Name can only contain Latin letters, hyphens and apostrophe. | Test\tPaul                                                                                                                                                                                                                                                       |
      | 20 | First Name can only contain Latin letters, hyphens and apostrophe. | Test!                                                                                                                                                                                                                                                            |
      | 21 | First Name can only contain Latin letters, hyphens and apostrophe. | O'                                                                                                                                                                                                                                                               |

  Scenario Outline: [FE] Last Name validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | <lastName>           |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    And user clicks the 'Add' button
    Then field "Last Name" shows error "<expectedError>"

    Examples:
      | №  | expectedError                                                     | lastName                                                                                                                                                                                                                                                         |
      | 1  | Last Name is mandatory.                                           |                                                                                                                                                                                                                                                                  |
      | 2  | Last Name must be at least 2 characters.                          | <SPACE>                                                                                                                                                                                                                                                          |
      | 3  | Last Name can only contain Latin letters, hyphens and apostrophe. | <SPACE><SPACE>                                                                                                                                                                                                                                                   |
      | 4  | Last Name must be at least 2 characters.                          | S                                                                                                                                                                                                                                                                |
      | 5  | Last Name must be at least 2 characters.                          | '                                                                                                                                                                                                                                                                |
      | 6  | Last Name can only contain Latin letters, hyphens and apostrophe. | Smith<SPACE>                                                                                                                                                                                                                                                     |
      | 7  | Last Name can only contain Latin letters, hyphens and apostrophe. | <SPACE>Smith                                                                                                                                                                                                                                                     |
      | 8  | Last Name can only contain Latin letters, hyphens and apostrophe. | Sm ith                                                                                                                                                                                                                                                           |
      | 9  | Last Name can only contain Latin letters, hyphens and apostrophe. | Sm1th                                                                                                                                                                                                                                                            |
      | 10 | Last Name can only contain Latin letters, hyphens and apostrophe. | Smith_                                                                                                                                                                                                                                                           |
      | 11 | Last Name can only contain Latin letters, hyphens and apostrophe. | Sm$th                                                                                                                                                                                                                                                            |
      | 12 | Last Name can only contain Latin letters, hyphens and apostrophe. | -Smith                                                                                                                                                                                                                                                           |
      | 13 | Last Name can only contain Latin letters, hyphens and apostrophe. | O''Connor                                                                                                                                                                                                                                                        |
      | 14 | Last Name can only contain Latin letters, hyphens and apostrophe. | Mc--Donald                                                                                                                                                                                                                                                       |
      | 15 | Last Name can only contain Latin letters, hyphens and apostrophe. | O'-Connor                                                                                                                                                                                                                                                        |
      | 16 | Last Name can only contain Latin letters, hyphens and apostrophe. | 'Connor                                                                                                                                                                                                                                                          |
      | 17 | Last Name can only contain Latin letters, hyphens and apostrophe. | O’Connor                                                                                                                                                                                                                                                         |
      | 18 | Last Name can only contain Latin letters, hyphens and apostrophe. | Jean–Paul                                                                                                                                                                                                                                                        |
      | 19 | Last Name must not exceed 255 characters.                         | AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaa |
      | 20 | Last Name can only contain Latin letters, hyphens and apostrophe. | Connor\tSmith                                                                                                                                                                                                                                                    |
      | 21 | Last Name can only contain Latin letters, hyphens and apostrophe. | O'                                                                                                                                                                                                                                                               |

  Scenario Outline: [FE] First Name / Last Name validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | <firstName>          |
      | Last Name       | <lastName>           |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    And user clicks the 'Add' button
    Then form throws generic error "<expectedError>"

    Examples:
      | № | firstName                                                                                                                           | lastName                                                                                                                               | expectedError                                              |
      | 1 | AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaa | BbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbb       | First Name and Last Name should not exceed 255 characters. |
      | 2 | AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaa       | BbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbBbbbbbbbbbbbbb | First Name and Last Name should not exceed 255 characters. |

  Scenario Outline: [FE] Email errors validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam            |
      | Last Name       | Smith           |
      | Role            | Bank Operator   |
      | Bank Name       | Bank of America |
      | Email           | <email>         |
      | Password        | Passw0rd        |
      | Repeat Password | Passw0rd        |
    And user clicks the 'Add' button
    Then field "Email" shows error "<expectedError>"

    Examples:
      | №  | email                            | expectedError                                 |
      | 1  |                                  | Email is mandatory.                           |
      | 2  | <SPACE>                          | Invalid email format. Ex. example@domain.com. |
      | 3  | <SPACE>invalid-email             | Invalid email format. Ex. example@domain.com. |
      | 4  | invalid-email<SPACE>             | Invalid email format. Ex. example@domain.com. |
      | 5  | invalid-email                    | Invalid email format. Ex. example@domain.com. |
      | 6  | user@test                        | Invalid email format. Ex. example@domain.com. |
      | 7  | @example.com                     | Invalid email format. Ex. example@domain.com. |
      | 8  | user@                            | Invalid email format. Ex. example@domain.com. |
      | 9  | user@@example.com                | Invalid email format. Ex. example@domain.com. |
      | 10 | user name@example.com            | Invalid email format. Ex. example@domain.com. |
      | 11 | user@.com                        | Invalid email format. Ex. example@domain.com. |
      | 12 | user@example.                    | Invalid email format. Ex. example@domain.com. |
      | 13 | user@exa_mple.com                | Invalid email format. Ex. example@domain.com. |
      | 14 | user@example.c                   | Invalid email format. Ex. example@domain.com. |
      | 15 | <SPACE>existing.user@example.com | Invalid email format. Ex. example@domain.com. |
      | 16 | Existing.User@Example.com<SPACE> | Invalid email format. Ex. example@domain.com. |

  Scenario Outline: [FE] Email uniqueness validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam            |
      | Last Name       | Smith           |
      | Role            | Bank Operator   |
      | Bank Name       | Bank of America |
      | Email           | <email>         |
      | Password        | Passw0rd        |
      | Repeat Password | Passw0rd        |
    And user clicks the 'Add' button
    Then form throws generic error "<expectedError>"

    Examples:
      | № | email                     | expectedError                       |
      | 1 | existing.user@example.com | User with this email already exists |
      | 2 | Existing.User@Example.com | User with this email already exists |

  Scenario Outline: [FE] Password policy and matching
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | <password>           |
      | Repeat Password | <repeat>             |
    And user clicks the 'Add' button
    Then the form shows error "<expectedError>"

    Examples:
      | №  | password       | repeat         | expectedError                                         |
      | 1  |                | any            | Password is mandatory.                                |
      | 2  | Passw0rd       |                | Repeat Password is mandatory.                         |
      | 3  | short1         | short1         | Password must be at least 8 characters.               |
      | 4  | Passw1d        | Passw1d        | Password must be at least 8 characters.               |
      | 5  | tooloooooong1  | tooloooooong1  | Password must not exceed 11 characters.               |
      | 6  | Passw0rd1234   | Passw0rd1234   | Password must not exceed 11 characters.               |
      | 7  | Password       | Password       | Password must include at least one digit and letters. |
      | 8  | Passwordxxa    | Passwordxxa    | Password must include at least one digit and letters. |
      | 9  | 123456q<SPACE> | 123456q<SPACE> | Password must include at least one digit and letters. |
      | 10 | <SPACE>123456q | <SPACE>123456q | Password must include at least one digit and letters. |
      | 11 | 1234<SPACE>56q | 1234<SPACE>56q | Password must include at least one digit and letters. |
      | 12 | Passw0rd       | Passw0rD       | Passwords do not match.                               |
      | 13 | 1234567        | 1234567        | Password must be at least 8 characters.               |
      | 14 | 123456789012   | 123456789012   | Password must not exceed 11 characters.               |

  Scenario Outline: [FE] Password is accepted when it meets the policy
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | <password>           |
      | Repeat Password | <password>           |
    And user clicks the 'Add' button
    And a confirmation toast is displayed: "User has been successfully added"
    And user is redirected to the 'Users' page

    Examples:
      | № | password    |
      | 1 | Passw0rd    |
      | 2 | Abcde1Ghij  |
      | 3 | Abcdef1Ghij |

  Scenario Outline: [FE] Phone number validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
      | Phone Number    | <phone>              |
    And user clicks the 'Add' button
    Then field "Phone Number" shows error "<expectedError>"

    Examples:
      | №  | phone                                                                                                                                                        | expectedError                                           |
      | 1  | <SPACE>+37378980064                                                                                                                                          | Phone Number must not exceed 12 characters.             |
      | 2  | <SPACE>+3737898006                                                                                                                                           | Must contain only digits and + prefix. Ex: +37366994400 |
      | 3  | +37378980064<SPACE>                                                                                                                                          | Phone Number must not exceed 12 characters.             |
      | 4  | +3737898006<SPACE>                                                                                                                                           | Must contain only digits and + prefix. Ex: +37366994400 |
      | 5  | +1234567890                                                                                                                                                  | Must contain + and 11 digits.                           |
      | 6  | +123456789012                                                                                                                                                | Phone Number must not exceed 12 characters.             |
      | 7  | 12345678901                                                                                                                                                  | Must contain + and 11 digits.                           |
      | 8  | + 12345678901                                                                                                                                                | Phone Number must not exceed 12 characters.             |
      | 9  | +123 45678901                                                                                                                                                | Phone Number must not exceed 12 characters.             |
      | 10 | +123-45678901                                                                                                                                                | Phone Number must not exceed 12 characters.             |
      | 11 | +1234567890a                                                                                                                                                 | Must contain only digits and + prefix. Ex: +37366994400 |
      | 12 | (+12345678901)                                                                                                                                               | Phone Number must not exceed 12 characters.             |
      | 13 | +12345678901,+10987654321                                                                                                                                    | Phone Number must not exceed 12 characters.             |
      | 14 | +12345678901 +10987654321                                                                                                                                    | Phone Number must not exceed 12 characters.             |
      | 15 | +12345678901++10987654321                                                                                                                                    | Phone Number must not exceed 12 characters.             |
      | 16 | +12345678901\n+10987654321                                                                                                                                   | Phone Number must not exceed 12 characters.             |
      | 17 | +1234567890+10987654321                                                                                                                                      | Phone Number must not exceed 12 characters.             |
      | 18 | +12345678901+1098765432                                                                                                                                      | Phone Number must not exceed 12 characters.             |
      | 19 | ＋12345678901                                                                                                                                                 | Must contain only digits and + prefix. Ex: +37366994400 |
      | 20 | +123456789                                                                                                                                                   | Must contain + and 11 digits.                           |
      | 21 | +12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901 | Phone Number must not exceed 12 characters.             |
      | 22 | <SPACE>                                                                                                                                                      | Must contain + and 11 digits.                           |

  Scenario Outline: [FE] Region validation
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
      | Region          | <region>             |
    And user clicks the 'Add' button
    Then field "Region" shows error "<expectedError>"

    Examples:
      | № | region                                                                                                                                                                                                                                                           | expectedError                                                                                             |
      | 1 | AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789sasdsas1 | Region must not exceed 250 characters.                                                                    |
      | 2 | Chisinau; DROP TABLE users;                                                                                                                                                                                                                                      | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 3 | Chisinau'; DROP TABLE users;--                                                                                                                                                                                                                                   | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 4 | <script>alert('xss')</script>                                                                                                                                                                                                                                    | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 5 | <img src=x onerror=alert('xss')>                                                                                                                                                                                                                                 | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 6 | Chisinau <script>                                                                                                                                                                                                                                                | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 7 | Chi$inau                                                                                                                                                                                                                                                         | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |
      | 8 | Chi{sinau}                                                                                                                                                                                                                                                       | Region can only contain Latin letters,digits, spaces, hyphens and apostrophe. Ex: Chisinau, str. Dacia, 1 |

  Scenario: [FE] Unhandled error displays generic message
    Given user is on the 'Add New User' page
    When user enters:
      | First Name      | Adam                 |
      | Last Name       | Smith                |
      | Role            | Bank Operator        |
      | Bank Name       | Bank of America      |
      | Email           | test-{uuid}@test.com |
      | Password        | Passw0rd             |
      | Repeat Password | Passw0rd             |
    And network connectivity issues happen
    And user clicks the 'Add' button
    Then form throws generic error "Something went wrong, please try again later."
