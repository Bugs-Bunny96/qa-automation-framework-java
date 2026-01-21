package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferMoneyRequest {
    private String payeeName;
    private String payeeAccountNumber;
    private String payeeRoutingNumber;
    private Double transactionAmount;
    private String payerName;
    private String payerAccountNumber;
    private String payerRoutingNumber;
    private String transactionDate;
    private String status;
}
