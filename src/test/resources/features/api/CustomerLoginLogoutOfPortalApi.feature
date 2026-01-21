@api @MDDAP003-79-api
Feature: Customer authentication (login / logout) API

  Scenario: [BE] [POST /login/customer] Successful customer login with valid credentials
    Given there is a customer login request with the following details:
      | accountName   | Nick Smith                  |
      | accountNumber | MDINCB000000100001234567000 |
      | routingNumber | MD-123456123                |
    When the customer login request is sent
    Then response status code is 200
    And response header "Content-Type" contains "application/json"
    Then the response JSON matches:
      | token         | matchesRegex('^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$') |
      | accountName   | matchesRegex( '^(?=.{5,255}$)[A-Za-z]{2,} [A-Za-z]{2,}$')        |
      | accountNumber | matchesRegex('^[A-Z]{6}[A-Z0-9]{4,21}$')                         |
      | routingNumber | matchesRegex( '^[A-Z]{2}-[0-9]{7,9}$')                           |
      | roles         | isEqualTo('[CUSTOMER]')                                          |

  Scenario Outline: [BE] [POST /login/customer] Login with invalid credentials — authentication denied
    When there is a customer login request with the following details:
      | accountName   | <accountName>   |
      | accountNumber | <accountNumber> |
      | routingNumber | <routingNumber> |
    And the customer login request is sent

    Then response status code is 400
    And response header "Content-Type" contains "application/json"
    And the response JSON matches:
      | errorDescription | isEqualTo('Invalid parameter.') |
      | errorType        | isEqualTo('WARNING')            |
      | recoverable      | isEqualTo('true')               |

    Examples:
      | accountName                                                                                                                                                                                                                                                      | accountNumber                        | routingNumber  |
      | N                                                                                                                                                                                                                                                                | MDINCB000000100001234567000          | MD-123456123   |
      | B N                                                                                                                                                                                                                                                              | MDINCB000000100001234567000          | MD-123456123   |
      | B   N                                                                                                                                                                                                                                                            | MDINCB000000100001234567000          | MD-123456123   |
      | Nn M                                                                                                                                                                                                                                                             | MDINCB000000100001234567000          | MD-123456123   |
      | Nn  Mm                                                                                                                                                                                                                                                           | MDINCB000000100001234567000          | MD-123456123   |
      | Ni                                                                                                                                                                                                                                                               | MDINCB000000100001234567000          | MD-123456123   |
      | Nick@Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       | ABC123                               | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000000000000 | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       | 1234@56789                           | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-12345       |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | MD-12345678901 |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          | AB@-1234567    |
      | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  Bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb         | MDINCB000000100001234567000          | MD-123456123   |
      | Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa Bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb | MDINCB000000100001234567000          | MD-123456123   |
      | Ni                                                                                                                                                                                                                                                               | ABC123                               | MD-12345       |
      | B N                                                                                                                                                                                                                                                              | 1234@56789                           | MD-12345       |
      | Nick@Smith                                                                                                                                                                                                                                                       | ABC123                               | AB@-1234567    |
      | Nn M                                                                                                                                                                                                                                                             | MDINCB000000100001234567000000000000 | MD-12345678901 |
      | Ni                                                                                                                                                                                                                                                               | 1234@56789                           | AB@-1234567    |
      | B   N                                                                                                                                                                                                                                                            | ABC123                               | AB@-1234567    |
      | N                                                                                                                                                                                                                                                                | ABC123                               | MD-12345       |
      | Ni                                                                                                                                                                                                                                                               | 1234@56789                           | AB@-123456     |
      | B N                                                                                                                                                                                                                                                              | ABC123                               | AB@-12         |
      | Nick@Smith                                                                                                                                                                                                                                                       | ABC123                               | AB@-12         |
      |                                                                                                                                                                                                                                                                  |                                      |                |
      |                                                                                                                                                                                                                                                                  |                                      | MD-123456123   |
      |                                                                                                                                                                                                                                                                  | MDINCB000000100001234567000          |                |
      | Nick Smith                                                                                                                                                                                                                                                       |                                      |                |
      |                                                                                                                                                                                                                                                                  | MDINCB000000100001234567000          | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       |                                      | MD-123456123   |
      | Nick Smith                                                                                                                                                                                                                                                       | MDINCB000000100001234567000          |                |

  Scenario Outline: [BE] [POST /login/customer] Login with valid credentials and INACTIVE Account Status — authentication denied
    When there is a customer login request with the following details:
      | accountName   | <accountName>   |
      | accountNumber | <accountNumber> |
      | routingNumber | <routingNumber> |
    And the customer login request is sent

    Then response status code is 401
    And response header "Content-Type" contains "application/json"
    And the response JSON matches:
      | errorCode        | isEqualTo('401')                                      |
      | errorDescription | isEqualTo('An error occurred during authentication.') |
      | errorType        | isEqualTo('CRITICAL')                                 |
      | recoverable      | isEqualTo('false')                                    |

    Examples:
      | accountName | accountNumber               | routingNumber |
      | Jane Wick   | MDINCB111111100001234555555 | MD-12344222   |

  Scenario: [BE] [POST /logout] Logout with valid token — session terminated
    Given there is a customer login request with the following details:
      | accountName   | Nick Smith                  |
      | accountNumber | MDINCB000000100001234567000 |
      | routingNumber | MD-123456123                |

    When the customer login request is sent
    Then response status code is 200
    And response header "Content-Type" contains "application/json"
    And field "token" is a non-empty string
    And save field "token" as auth token for subsequent requests

    When POST request for 'logout' endpoint
    Then response status code is 204
    And response body is empty

    When GET request for 'accounts' endpoint with bearer auth token
    Then response status code is 401
    And response body equals "Token is blacklisted"
    And response header "Content-Type" contains "text/plain" if present