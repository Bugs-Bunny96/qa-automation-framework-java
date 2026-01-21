@api @MDDAP003-80-api
Feature: Transfer Money - Initiate Payment API

  Background:
    Given customer auth token is generated with valid credentials:
      | accountName   | Adam Ross       |
      | accountNumber | VCBANK123456789 |
      | routingNumber | VC-123456789    |

  @api @MDDAP003-80-tc-api-1
  Scenario: Successful CoP validation and payment submission via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson     |
      | payeeAccountNumber | MOLDINWG56      |
      | payeeRoutingNumber | EN-20777213     |
      | transactionAmount  | 111.11          |
      | payerName          | Adam Ross       |
      | payerAccountNumber | VCBANK123456789 |
      | payerRoutingNumber | VC-123456789    |
      | transactionDate    | <CurrentDate>   |
      | status             | PROCESSING      |
    Then response status code is 201
    Then the response JSON matches:
      | id                 | not('')                                |
      | payeeName          | isEqualTo('Leon Wilson')               |
      | payeeAccountNumber | isEqualTo('MOLDINWG56')                |
      | payeeRoutingNumber | isEqualTo('EN-20777213')               |
      | transactionAmount  | isEqualTo('111.11')                    |
      | payerName          | isEqualTo('Adam Ross')                 |
      | payerAccountNumber | isEqualTo('VCBANK123456789')           |
      | payerRoutingNumber | isEqualTo('VC-123456789')              |
      | transactionDate    | matchesRegex('^\\d{4}-\\d{2}-\\d{2}$') |
      | status             | isEqualTo('PROCESSING')                |
    And the transaction with this 'Id' is saved in the database

#  @api @MDDAP003-80-tc-api-2
#  Scenario Outline: Validation failed - no matching payee and payer data via API
#    When POST request for 'transfer' endpoint with bearer auth token
#      | payeeName          | Leon Wilson   |
#      | payeeAccountNumber | MOLDINWG56 |
#      | payeeRoutingNumber | EN-20777213    |
#      | transactionAmount  | 111.11          |
#      | payerName          | Adam Ross       |
#      | payerAccountNumber | VCBANK123456789 |
#      | payerRoutingNumber | VC-123456789    |
#      | transactionDate    | <CurrentDate>   |
#      | status             | PROCESSING      |
#    Then response status code is 400
#        And the response JSON matches:
#      | errorDescription | isEqualTo('<expectedMessage>') |
#
#    Examples:
#      | № | <payeeName> | <payeeAccountNumber> | <payeeRoutingNumber> | <payerName> | <payerAccountNumber> | <payerRoutingNumber> | <transactionDate> | <status> |
#

  @api @MDDAP003-80-tc-api-3
  Scenario Outline: Payee Name validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | <payeeName>     |
      | payeeAccountNumber | MOLDINWG56      |
      | payeeRoutingNumber | EN-20777213     |
      | transactionAmount  | 111.11          |
      | payerName          | Adam Ross       |
      | payerAccountNumber | VCBANK123456789 |
      | payerRoutingNumber | VC-123456789    |
      | transactionDate    | <CurrentDate>   |
      | status             | PROCESSING      |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | № | payeeName  | expectedMessage    |
      | 1 | John       | Invalid parameter. |
      | 2 | Jöhn Smith | Invalid parameter. |
      | 3 | John_Smith | Invalid parameter. |
      | 4 | John-Smith | Invalid parameter. |
      | 5 | 256_chars  | Invalid parameter. |

  @api @MDDAP003-80-tc-api-4
  Scenario Outline: Payer Name validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson     |
      | payeeAccountNumber | MOLDINWG56      |
      | payeeRoutingNumber | EN-20777213     |
      | transactionAmount  | 111.11          |
      | payerName          | <payerName>     |
      | payerAccountNumber | VCBANK123456789 |
      | payerRoutingNumber | VC-123456789    |
      | transactionDate    | <CurrentDate>   |
      | status             | PROCESSING      |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | № | payerName  | expectedMessage    |
      | 1 | John       | Invalid parameter. |
      | 2 | Jöhn Smith | Invalid parameter. |
      | 3 | John_Smith | Invalid parameter. |
      | 4 | John-Smith | Invalid parameter. |
      | 5 | 256_chars  | Invalid parameter. |

  @api @MDDAP003-80-tc-api-5
  Scenario Outline: Payee Account Number validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson          |
      | payeeAccountNumber | <payeeAccountNumber> |
      | payeeRoutingNumber | EN-20777213          |
      | transactionAmount  | 111.11               |
      | payerName          | Adam Ross            |
      | payerAccountNumber | VCBANK123456789      |
      | payerRoutingNumber | VC-123456789         |
      | transactionDate    | <CurrentDate>        |
      | status             | PROCESSING           |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | №  | payeeAccountNumber                | expectedMessage    |
      | 1  | MDINC0001                         | Invalid parameter. |
      | 2  | MDINCB0000000000012345670000      | Invalid parameter. |
      | 3  | MDINB00001                        | Invalid parameter. |
      | 4  | MD1NCB00000000001234567000        | Invalid parameter. |
      | 5  | 0000000000                        | Invalid parameter. |
      | 6  | MDINCB123                         | Invalid parameter. |
      | 7  | MDINCB000000000001234567000123    | Invalid parameter. |
      | 8  | MDINCB00000<SPACE>00001234567000  | Invalid parameter. |
      | 9  | <SPACE>MDINCB00000000001234567000 | Invalid parameter. |
      | 10 | MDINCB00000000001234567000<SPACE> | Invalid parameter. |
      | 11 | MDINCB00000-00001234567000        | Invalid parameter. |
      | 12 | MDINCB0000000000123456700!        | Invalid parameter. |
      | 13 | MDINCb00000000001234567000X       | Invalid parameter. |
      | 14 | mdincb00000000001234567000        | Invalid parameter. |
      | 15 | MdInCb00000000001234567000        | Invalid parameter. |
      | 16 |                                   | Invalid parameter. |
      | 17 | <SPACE>                           | Invalid parameter. |
      | 18 | <SPACE><SPACE>                    | Invalid parameter. |
      | 19 | ABC123DEF0000                     | Invalid parameter. |
      | 20 | МDINCB00000000001234567000        | Invalid parameter. |
      | 21 | MDÍNCB00000000001234567000        | Invalid parameter. |

  @api @MDDAP003-80-tc-api-6
  Scenario Outline: Payer Account Number validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson          |
      | payeeAccountNumber | MOLDINWG56           |
      | payeeRoutingNumber | EN-20777213          |
      | transactionAmount  | 111.11               |
      | payerName          | Adam Ross            |
      | payerAccountNumber | <payerAccountNumber> |
      | payerRoutingNumber | VC-123456789         |
      | transactionDate    | <CurrentDate>        |
      | status             | PROCESSING           |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | №  | payerAccountNumber                | expectedMessage    |
      | 1  | MDINC0001                         | Invalid parameter. |
      | 2  | MDINCB0000000000012345670000      | Invalid parameter. |
      | 3  | MDINB00001                        | Invalid parameter. |
      | 4  | MD1NCB00000000001234567000        | Invalid parameter. |
      | 5  | 0000000000                        | Invalid parameter. |
      | 6  | MDINCB123                         | Invalid parameter. |
      | 7  | MDINCB000000000001234567000123    | Invalid parameter. |
      | 8  | MDINCB00000<SPACE>00001234567000  | Invalid parameter. |
      | 9  | <SPACE>MDINCB00000000001234567000 | Invalid parameter. |
      | 10 | MDINCB00000000001234567000<SPACE> | Invalid parameter. |
      | 11 | MDINCB00000-00001234567000        | Invalid parameter. |
      | 12 | MDINCB0000000000123456700!        | Invalid parameter. |
      | 13 | MDINCb00000000001234567000X       | Invalid parameter. |
      | 14 | mdincb00000000001234567000        | Invalid parameter. |
      | 15 | MdInCb00000000001234567000        | Invalid parameter. |
      | 16 |                                   | Invalid parameter. |
      | 17 | <SPACE>                           | Invalid parameter. |
      | 18 | <SPACE><SPACE>                    | Invalid parameter. |
      | 19 | ABC123DEF0000                     | Invalid parameter. |
      | 20 | МDINCB00000000001234567000        | Invalid parameter. |
      | 21 | MDÍNCB00000000001234567000        | Invalid parameter. |

  @api @MDDAP003-80-tc-api-7
  Scenario Outline: Payee Routing Number validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson          |
      | payeeAccountNumber | MOLDINWG56           |
      | payeeRoutingNumber | <payeeRoutingNumber> |
      | transactionAmount  | 111.11               |
      | payerName          | Adam Ross            |
      | payerAccountNumber | VCBANK123456789      |
      | payerRoutingNumber | VC-123456789         |
      | transactionDate    | <CurrentDate>        |
      | status             | PROCESSING           |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | №  | payeeRoutingNumber | expectedMessage    |
      | 1  | A-123456789        | Invalid parameter. |
      | 2  | ABC-1234567        | Invalid parameter. |
      | 3  | AB123456789        | Invalid parameter. |
      | 4  | AB--1234567        | Invalid parameter. |
      | 5  | A-B-1234567        | Invalid parameter. |
      | 6  | AB-123456          | Invalid parameter. |
      | 7  | AB-1234567890      | Invalid parameter. |
      | 8  | AB-12345A789       | Invalid parameter. |
      | 9  | AB-12345!789       | Invalid parameter. |
      | 10 | 001-1234567        | Invalid parameter. |
      | 11 | 12-1234567         | Invalid parameter. |
      | 12 | A1-1234567         | Invalid parameter. |
      | 13 | AB-1234567<SPACE>  | Invalid parameter. |
      | 14 | AB-1234<SPACE>567  | Invalid parameter. |
      | 15 | <SPACE>AB-1234567  | Invalid parameter. |
      | 16 | AB<SPACE>-1234567  | Invalid parameter. |
      | 17 | ab-1234567         | Invalid parameter. |
      | 18 | Ab-1234567         | Invalid parameter. |
      | 19 | AB-123456          | Invalid parameter. |
      | 20 | AB-1234567890      | Invalid parameter. |
      | 21 | AB-                | Invalid parameter. |
      | 22 | AB-1234567-        | Invalid parameter. |
      | 23 | -123456789         | Invalid parameter. |

  @api @MDDAP003-80-tc-api-8
  Scenario Outline: Payer Routing Number validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson          |
      | payeeAccountNumber | MOLDINWG56           |
      | payeeRoutingNumber | EN-20777213          |
      | transactionAmount  | 111.11               |
      | payerName          | Adam Ross            |
      | payerAccountNumber | VCBANK123456789      |
      | payerRoutingNumber | <payerRoutingNumber> |
      | transactionDate    | <CurrentDate>        |
      | status             | PROCESSING           |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | №  | payerRoutingNumber | expectedMessage    |
      | 1  | A-123456789        | Invalid parameter. |
      | 2  | ABC-1234567        | Invalid parameter. |
      | 3  | AB123456789        | Invalid parameter. |
      | 4  | AB--1234567        | Invalid parameter. |
      | 5  | A-B-1234567        | Invalid parameter. |
      | 6  | AB-123456          | Invalid parameter. |
      | 7  | AB-1234567890      | Invalid parameter. |
      | 8  | AB-12345A789       | Invalid parameter. |
      | 9  | AB-12345!789       | Invalid parameter. |
      | 10 | 001-1234567        | Invalid parameter. |
      | 11 | 12-1234567         | Invalid parameter. |
      | 12 | A1-1234567         | Invalid parameter. |
      | 13 | AB-1234567<SPACE>  | Invalid parameter. |
      | 14 | AB-1234<SPACE>567  | Invalid parameter. |
      | 15 | <SPACE>AB-1234567  | Invalid parameter. |
      | 16 | AB<SPACE>-1234567  | Invalid parameter. |
      | 17 | ab-1234567         | Invalid parameter. |
      | 18 | Ab-1234567         | Invalid parameter. |
      | 19 | AB-123456          | Invalid parameter. |
      | 20 | AB-1234567890      | Invalid parameter. |
      | 21 | AB-                | Invalid parameter. |
      | 22 | AB-1234567-        | Invalid parameter. |
      | 23 | -123456789         | Invalid parameter. |

  @api @MDDAP003-80-tc-api-9
  Scenario Outline: transactionAmount validation - invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson         |
      | payeeAccountNumber | MOLDINWG56          |
      | payeeRoutingNumber | EN-20777213         |
      | transactionAmount  | <transactionAmount> |
      | payerName          | Adam Ross           |
      | payerAccountNumber | VCBANK123456789     |
      | payerRoutingNumber | VC-123456789        |
      | transactionDate    | <CurrentDate>       |
      | status             | PROCESSING          |

    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | № | transactionAmount | expectedMessage    |
      | 1 | -100              | Invalid parameter. |
      | 2 | -0.01             | Invalid parameter. |
      | 3 | 100.123           | Invalid parameter. |
      | 7 | 00.123            | Invalid parameter. |

  @api @MDDAP003-80-tc-api-10
  Scenario Outline: transactionDate validation – invalid format via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson       |
      | payeeAccountNumber | MOLDINWG56        |
      | payeeRoutingNumber | EN-20777213       |
      | transactionAmount  | 111.11            |
      | payerName          | Adam Ross         |
      | payerAccountNumber | VCBANK123456789   |
      | payerRoutingNumber | VC-123456789      |
      | transactionDate    | <transactionDate> |
      | status             | PROCESSING        |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | №  | transactionDate | expectedMessage    |
      | 1  |                 | Invalid parameter. |
      | 2  | <SPACE>         | Invalid parameter. |
      | 3  | <SPACE><SPACE>  | Invalid parameter. |
      | 4  | abcd            | Invalid parameter. |
      | 5  | 2025-13-01      | Invalid parameter. |
      | 6  | 2025-00-10      | Invalid parameter. |
      | 7  | 2025-02-30      | Invalid parameter. |
      | 8  | 02-12-2025      | Invalid parameter. |
      | 9  | 2025/12/02      | Invalid parameter. |
      | 10 | 2025-2-2        | Invalid parameter. |
      | 11 | 20251202        | Invalid parameter. |

  @api @MDDAP003-80-tc-api-11
  Scenario Outline: transactionDate validation – past and future dates via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson       |
      | payeeAccountNumber | MOLDINWG56        |
      | payeeRoutingNumber | EN-20777213       |
      | transactionAmount  | 111.11            |
      | payerName          | Adam Ross         |
      | payerAccountNumber | VCBANK123456789   |
      | payerRoutingNumber | VC-123456789      |
      | transactionDate    | <transactionDate> |
      | status             | PROCESSING        |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | № | transactionDate | expectedMessage    |
      | 1 | 2020-01-01      | Invalid parameter. |
      | 2 | 1999-12-31      | Invalid parameter. |
      | 3 | 2100-01-01      | Invalid parameter. |
      | 4 | 2099-12-31      | Invalid parameter. |

  @api @MDDAP003-80-tc-api-12
  Scenario Outline: status validation – invalid values via API
    When POST request for 'transfer' endpoint with bearer auth token
      | payeeName          | Leon Wilson     |
      | payeeAccountNumber | MOLDINWG56      |
      | payeeRoutingNumber | EN-20777213     |
      | transactionAmount  | 111.11          |
      | payerName          | Adam Ross       |
      | payerAccountNumber | VCBANK123456789 |
      | payerRoutingNumber | VC-123456789    |
      | transactionDate    | <CurrentDate>   |
      | status             | <status>        |
    Then response status code is 400
    And the response JSON matches:
      | errorDescription | isEqualTo('<expectedMessage>') |

    Examples:
      | № | status         | expectedMessage    |
      | 1 |                | Invalid parameter. |
      | 2 | <SPACE>        | Invalid parameter. |
      | 3 | <SPACE><SPACE> | Invalid parameter. |
      | 4 | DONE           | Invalid parameter. |
      | 5 | FAILED         | Invalid status.    |
      | 6 | CANCELLED      | Invalid parameter. |
      | 7 | INVALID        | Invalid parameter. |
      | 8 | XXX            | Invalid parameter. |
      | 9 | processing     | Invalid parameter. |

  @api @MDDAP003-80-tc-api-13
  Scenario: Transfer endpoint rejects request without bearer token
    When POST request for 'transfer' endpoint without bearer auth token
      | payeeName          | Leon Wilson     |
      | payeeAccountNumber | MOLDINWG56      |
      | payeeRoutingNumber | EN-20777213     |
      | transactionAmount  | 101.11          |
      | payerName          | Adam Ross       |
      | payerAccountNumber | VCBANK123456789 |
      | payerRoutingNumber | VC-123456789    |
      | transactionDate    | <CurrentDate>   |
      | status             | PROCESSING      |
    Then response status code is 401
