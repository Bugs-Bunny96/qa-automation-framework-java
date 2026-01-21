@api @MDDAP003-4-api
Feature: Manage Users API

  Scenario: [BE] Requires authentication — GET /user-roles
    When a GET request is sent for the 'user-roles' endpoint without bearer auth token
    Then response status code is 401

  Scenario: [BE] Successful retrieval with schema and values — GET /user-roles
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a GET request is sent for the 'user-roles' endpoint
    Then response status code is 200
    And the response JSON matches:
      | [0].role | isEqualTo('BANK_OPERATOR')        |
      | [1].role | isEqualTo('SYSTEM_ADMINISTRATOR') |

  Scenario: [BE] Requires authentication for GET /banks
    When a GET request is sent for the 'banks' endpoint without bearer auth token
    Then response status code is 401

  Scenario: [BE] Successful retrieval with schema — GET /banks
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a GET request is sent for the 'banks' endpoint
    Then response status code is 200
    And response body is a non-empty JSON array

  Scenario Outline: [BE] Successful user creation
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |

    When a POST request is sent for the 'users' endpoint
      | bankId         | <bankId>             |
      | userName       | adam.ross            |
      | role           | <role>               |
      | region         | West                 |
      | phoneNumber    | +37369123456         |
      | email          | test-{uuid}@test.com |
      | password       | Passw0rd             |
      | repeatPassword | Passw0rd             |
    Then response status code is <statusCode>
    And the response JSON matches:
      | userId      | matchesRegex('^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89aAbB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$') |
      | bankId      | <bankIdMatcher>                                                                                            |
      | userName    | isEqualTo('adam.ross')                                                                                      |
      | role        | isEqualTo('<role>')                                                                                        |
      | region      | isEqualTo('West')                                                                                          |
      | phoneNumber | isEqualTo('+37369123456')                                                                                  |
      | email       | matchesRegex('^test-[\\w-]{36}@test\\.com$')                                                               |
      | status      | isEqualTo('active')                                                                                        |
      | createdAt   | matchesRegex('^\\d{4}-\\d{2}-\\d{2}T.+Z$')                                                                 |
      | updatedAt   | matchesRegex('^\\d{4}-\\d{2}-\\d{2}T.+Z$')                                                                 |
    And response body does not contain:
      | password |
    And the user with this 'Id' is saved in the database
    Examples:
      | bankId                               | role                 | statusCode | bankIdMatcher                                     |
      | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | BANK_OPERATOR        | 200        | isEqualTo('b70a8cff-5f6f-4ae7-bf66-57ca87e97b57') |
      |                                      | SYSTEM_ADMINISTRATOR | 200        | doesNotExist()                                    |

  Scenario: [BE] Failed to create a with the SYSTEM_ADMINISTRATOR role
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |

    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | SYSTEM_ADMINISTRATOR                 |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 400

  Scenario Outline: [BE] Password that meets policy is accepted
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |

    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | <password>                           |
      | repeatPassword | <password>                           |
    Then response status code is 200
    And response body does not contain:
      | password     |
      | passwordHash |

    Examples:
      | № | password    |
      | 1 | Passw0rd    |
      | 2 | Abcde1Ghij  |
      | 3 | Abcdef1Ghij |

  Scenario: [BE] Forbidden for non-SYSTEM_ADMINISTRATOR roles
    Given auth token is generated with valid credentials:
      | email    | bank@cor.com |
      | password | Cop_2025     |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 403

  Scenario: [BE] Unauthorized without token
    When a POST request is sent for the 'users' endpoint without bearer auth token
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 401

  Scenario Outline: [BE] Mandatory fields and basic business validation
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | <bankId>     |
      | userName       | <userName>   |
      | role           | <role>       |
      | region         | West         |
      | phoneNumber    | +37369123456 |
      | email          | <email>      |
      | password       | Passw0rd     |
      | repeatPassword | Passw0rd     |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | №  | bankId                               | userName  | role          | email                | expectedMessage    |
      | 1  |                                      | adam.ross  | BANK_OPERATOR | test-{uuid}@test.com | BankId is missing. |
      | 2  | <SPACE>                              | adam.ross  | BANK_OPERATOR | test-{uuid}@test.com | BankId is missing. |
      | 3  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |           | BANK_OPERATOR | test-{uuid}@test.com | Invalid parameter. |
      | 4  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | <SPACE>   | BANK_OPERATOR | test-{uuid}@test.com | Invalid parameter. |
      | 5  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | john..doe | BANK_OPERATOR | test-{uuid}@test.com | Invalid parameter. |
      | 6  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | adam.ross  |               | test-{uuid}@test.com | Invalid parameter. |
      | 7  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | adam.ross  | <SPACE>       | test-{uuid}@test.com | Invalid parameter. |
      | 8  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | adam.ross  | CUSTOMER      | test-{uuid}@test.com | Invalid parameter. |
      | 9  | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | adam.ross  | BANK_OPERATOR |                      | Invalid parameter. |
      | 10 | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 | adam.ross  | BANK_OPERATOR | <SPACE>              | Invalid parameter. |

  Scenario Outline: [BE] Email format validation errors
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         |                                      |
      | phoneNumber    |                                      |
      | email          | <email>                              |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | №  | email                            | expectedMessage    |
      | 1  |                                  | Invalid parameter. |
      | 2  | <SPACE>                          | Invalid parameter. |
      | 3  | <SPACE>invalid-email             | Invalid parameter. |
      | 4  | invalid-email<SPACE>             | Invalid parameter. |
      | 5  | invalid-email                    | Invalid parameter. |
      | 6  | user@test                        | Invalid parameter. |
      | 7  | @example.com                     | Invalid parameter. |
      | 8  | user@                            | Invalid parameter. |
      | 9  | user@@example.com                | Invalid parameter. |
      | 10 | user name@example.com            | Invalid parameter. |
      | 11 | user@.com                        | Invalid parameter. |
      | 12 | user@example.                    | Invalid parameter. |
      | 13 | user@exa_mple.com                | Invalid parameter. |
      | 14 | user@example.c                   | Invalid parameter. |
      | 15 | <SPACE>existing.user@example.com | Invalid parameter. |
      | 16 | Existing.User@Example.com<SPACE> | Invalid parameter. |

  Scenario Outline: [BE] Password and Repeat Password validation errors
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         |                                      |
      | phoneNumber    |                                      |
      | email          | test-{uuid}@test.com                 |
      | password       | <password>                           |
      | repeatPassword | <repeatPassword>                     |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | №  | password      | repeatPassword | expectedMessage         |
      | 1  |               | any            | Invalid parameter.      |
      | 2  | Passw0rd      |                | Invalid parameter.      |
      | 3  | short1        | short1         | Invalid parameter.      |
      | 4  | Passw1d       | Passw1d        | Invalid parameter.      |
      | 5  | tooloooooong1 | tooloooooong1  | Invalid parameter.      |
      | 6  | Passw0rd1234  | Passw0rd1234   | Invalid parameter.      |
      | 7  | Password      | Password       | Invalid parameter.      |
      | 8  | 1234567       | 1234567        | Invalid parameter.      |
      | 9  | 123456789012  | 123456789012   | Invalid parameter.      |
      | 10 | Passwordxxa   | Passwordxxa    | Invalid parameter.      |
      | 11 | 12345q<SPACE> | 123456q<SPACE> | Invalid parameter.      |
      | 12 | <SPACE>12345q | <SPACE>123456q | Invalid parameter.      |
      | 13 | 123<SPACE>56q | 1234<SPACE>56q | Invalid parameter.      |
      | 14 | Passw0rd      | Passw0rD       | Passwords do not match. |

  Scenario Outline: [BE] Phone number validation errors
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         |                                      |
      | phoneNumber    | <phoneNumber>                        |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | №  | phoneNumber                                                                                                                                                  | expectedMessage    |
      | 1  | <SPACE>                                                                                                                                                      | Invalid parameter. |
      | 2  | <SPACE>+37378980064                                                                                                                                          | Invalid parameter. |
      | 3  | <SPACE>+3737898006                                                                                                                                           | Invalid parameter. |
      | 4  | +37378980064<SPACE>                                                                                                                                          | Invalid parameter. |
      | 5  | +3737898006<SPACE>                                                                                                                                           | Invalid parameter. |
      | 6  | +1234567890                                                                                                                                                  | Invalid parameter. |
      | 7  | +123456789012                                                                                                                                                | Invalid parameter. |
      | 8  | 12345678901                                                                                                                                                  | Invalid parameter. |
      | 9  | + 12345678901                                                                                                                                                | Invalid parameter. |
      | 10 | +123 45678901                                                                                                                                                | Invalid parameter. |
      | 11 | +123-45678901                                                                                                                                                | Invalid parameter. |
      | 12 | +1234567890a                                                                                                                                                 | Invalid parameter. |
      | 13 | (+12345678901)                                                                                                                                               | Invalid parameter. |
      | 14 | +12345678901,+10987654321                                                                                                                                    | Invalid parameter. |
      | 15 | +12345678901 +10987654321                                                                                                                                    | Invalid parameter. |
      | 16 | +12345678901++10987654321                                                                                                                                    | Invalid parameter. |
      | 17 | +12345678901\n+10987654321                                                                                                                                   | Invalid parameter. |
      | 18 | +1234567890+10987654321                                                                                                                                      | Invalid parameter. |
      | 19 | +12345678901+1098765432                                                                                                                                      | Invalid parameter. |
      | 20 | ＋12345678901                                                                                                                                                 | Invalid parameter. |
      | 21 | +123456789                                                                                                                                                   | Invalid parameter. |
      | 22 | +12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901+10987654321+12345678901 | Invalid parameter. |

  Scenario Outline: [BE] Region validation errors
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | adam.ross                            |
      | role           | BANK_OPERATOR                        |
      | region         | <region>                             |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | № | region                                                                                                                                                                                                                                                           | expectedMessage    |
      | 1 | AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AbcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789sasdsas1 | Invalid parameter. |
      | 2 | Chisinau; DROP TABLE users;                                                                                                                                                                                                                                      | Invalid parameter. |
      | 3 | Chisinau'; DROP TABLE users;--                                                                                                                                                                                                                                   | Invalid parameter. |
      | 4 | <script>alert('xss')</script>                                                                                                                                                                                                                                    | Invalid parameter. |
      | 5 | <img src=x onerror=alert('xss')>                                                                                                                                                                                                                                 | Invalid parameter. |
      | 6 | Chisinau <script>                                                                                                                                                                                                                                                | Invalid parameter. |
      | 7 | Chi$inau                                                                                                                                                                                                                                                         | Invalid parameter. |
      | 8 | Chi{sinau}                                                                                                                                                                                                                                                       | Invalid parameter. |

  Scenario Outline: [BE] userName composition from FirstName and LastName
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | <userName>                           |
      | role           | BANK_OPERATOR                        |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | test-{uuid}@test.com                 |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |
    Examples:
      | №  | userName                                                                                                                                                                                                                                                         | expectedMessage    |
      | 1  | .Smith                                                                                                                                                                                                                                                           | Invalid parameter. |
      | 2  | <SPACE>.Smith                                                                                                                                                                                                                                                    | Invalid parameter. |
      | 3  | <SPACE><SPACE>.Smith                                                                                                                                                                                                                                             | Invalid parameter. |
      | 4  | John.<SPACE>                                                                                                                                                                                                                                                     | Invalid parameter. |
      | 5  | John.<SPACE><SPACE>                                                                                                                                                                                                                                              | Invalid parameter. |
      | 6  | John.                                                                                                                                                                                                                                                            | Invalid parameter. |
      | 7  | J.Smith                                                                                                                                                                                                                                                          | Invalid parameter. |
      | 8  | John.S                                                                                                                                                                                                                                                           | Invalid parameter. |
      | 9  | -.Smith                                                                                                                                                                                                                                                          | Invalid parameter. |
      | 10 | John.'                                                                                                                                                                                                                                                           | Invalid parameter. |
      | 11 | John<SPACE>.Smith                                                                                                                                                                                                                                                | Invalid parameter. |
      | 12 | <SPACE>John.Smith                                                                                                                                                                                                                                                | Invalid parameter. |
      | 13 | Jo hn.Smith                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 14 | John.Smith<SPACE>                                                                                                                                                                                                                                                | Invalid parameter. |
      | 15 | John.<SPACE>Smith                                                                                                                                                                                                                                                | Invalid parameter. |
      | 16 | J0hn.Smith                                                                                                                                                                                                                                                       | Invalid parameter. |
      | 17 | John.Sm!th                                                                                                                                                                                                                                                       | Invalid parameter. |
      | 18 | John_.Smith                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 19 | John.Sm th                                                                                                                                                                                                                                                       | Invalid parameter. |
      | 20 | Jo$n.Dq                                                                                                                                                                                                                                                          | Invalid parameter. |
      | 21 | -John.Smith                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 22 | John.Smith-                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 23 | O''Connor.Smith                                                                                                                                                                                                                                                  | Invalid parameter. |
      | 24 | John--Paul.Smith                                                                                                                                                                                                                                                 | Invalid parameter. |
      | 25 | O'-Connor.Smith                                                                                                                                                                                                                                                  | Invalid parameter. |
      | 26 | 'John.Smith                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 27 | John.O’Connor                                                                                                                                                                                                                                                    | Invalid parameter. |
      | 28 | John.Jean–Paul                                                                                                                                                                                                                                                   | Invalid parameter. |
      | 29 | Élodie.Smith                                                                                                                                                                                                                                                     | Invalid parameter. |
      | 30 | John.Smіth                                                                                                                                                                                                                                                       | Invalid parameter. |
      | 31 | John.O''                                                                                                                                                                                                                                                         | Invalid parameter. |
      | 32 | John.O-                                                                                                                                                                                                                                                          | Invalid parameter. |
      | 33 | John.O'-Connor                                                                                                                                                                                                                                                   | Invalid parameter. |
      | 34 | John.Mc--Donald                                                                                                                                                                                                                                                  | Invalid parameter. |
      | 35 | John\tPaul.Smith                                                                                                                                                                                                                                                 | Invalid parameter. |
      | 36 | John!.Smith                                                                                                                                                                                                                                                      | Invalid parameter. |
      | 37 | O'.Connor                                                                                                                                                                                                                                                        | Invalid parameter. |
      | 38 | AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaa.AaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaaaaaAaaaaaa | Invalid parameter. |

  Scenario: [BE] Duplicate email — case-insensitive and trims spaces
    Given auth token is generated with valid credentials:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When a POST request is sent for the 'users' endpoint
      | bankId         | b70a8cff-5f6f-4ae7-bf66-57ca87e97b57 |
      | userName       | existing.user                        |
      | role           | BANK_OPERATOR                        |
      | region         | West                                 |
      | phoneNumber    | +37369123456                         |
      | email          | existing.user@example.com            |
      | password       | Passw0rd                             |
      | repeatPassword | Passw0rd                             |
    Then response status code is 409
    And the response JSON matches:
      | errorDescription | isEqualTo('User with this email already exists') |
