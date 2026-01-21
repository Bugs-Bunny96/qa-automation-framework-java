package org.example.DB;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class Transaction {
    private UUID id;
    private String payeeName;
    private String payeeAccountNumber;
    private String payeeRoutingNumber;
    private String payerName;
    private String payerAccountNumber;
    private String payerRoutingNumber;
    private BigDecimal transactionAmount;
    private LocalDate transactionDate;
    private String transactionStatus;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}