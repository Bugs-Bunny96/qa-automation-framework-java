@api @MDDAP003-5-api
Feature: Portal authentication (login / logout) API

  Scenario: [BE] POST /login — response body schema validation — success schema
    Given there is a login request with the following details:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When the login request is sent
    Then response status code is 200
    And response header "Content-Type" contains "application/json"
    And response body matches JSON schema "login-success-schema.json"
    Then the response JSON matches:
      | token    | matchesRegex('^[A-Za-z0-9-_]+\.[A-Za-z0-9-_]+\.[A-Za-z0-9-_]+$')                                           |
      | userId   | matchesRegex('^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89aAbB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$') |
      | userName | isEqualTo('System.Administrator')                                                                          |
      | roles    | isEqualTo('[SYSTEM_ADMINISTRATOR]')                                                                        |

  Scenario: [BE] POST /login — response body schema validation — error schema
    Given there is a login request with the following details:
      | email    | user@example.com |
      | password | test12345        |
    When the login request is sent
    Then response status code is 401
    And response header "Content-Type" contains "application/json"
    And response body matches JSON schema "login-error-schema.json"
    Then the response JSON matches:
      | errorCode        | isEqualTo('401')                                 |
      | errorDescription | isEqualTo('Email and/or password is incorrect.') |
      | errorType        | isEqualTo('CRITICAL')                            |
      | recoverable      | isEqualTo('false')                               |

  Scenario: [BE] [POST /login] Successful login with valid credentials
    Given there is a login request with the following details:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When the login request is sent
    Then response status code is 200
    And response header "Content-Type" contains "application/json"
    Then the response JSON matches:
      | token    | matchesRegex('^[A-Za-z0-9-_]+\.[A-Za-z0-9-_]+\.[A-Za-z0-9-_]+$')                                           |
      | userId   | matchesRegex('^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89aAbB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$') |
      | userName | isEqualTo('System.Administrator')                                                                          |
      | roles    | isEqualTo('[SYSTEM_ADMINISTRATOR]')                                                                        |

  Scenario: [BE] [POST /login] Login with invalid credentials — authentication denied
    Given there is a login request with the following details:
      | email    | user@example.com |
      | password | test12345        |
    When the login request is sent
    Then response status code is 401
    And response header "Content-Type" contains "application/json"
    Then the response JSON matches:
      | errorCode        | isEqualTo('401')                                 |
      | errorDescription | isEqualTo('Email and/or password is incorrect.') |
      | errorType        | isEqualTo('CRITICAL')                            |
      | recoverable      | isEqualTo('false')                               |

  Scenario: [BE] [POST /logout] Logout with valid token — session terminated
    Given there is a login request with the following details:
      | email    | admin@cor.com |
      | password | Cop_2025      |
    When the login request is sent
    Then response status code is 200
    And response header "Content-Type" contains "application/json"
    And field "token" is a non-empty string
    And save field "token" as auth token for subsequent requests

    When POST request for 'logout' endpoint with bearer auth token
    Then response status code is 204
    And response body is empty

    When GET request for 'accounts' endpoint with bearer auth token
    Then response status code is 401
    And response body equals "Token is blacklisted"
    And response header "Content-Type" contains "text/plain" if present