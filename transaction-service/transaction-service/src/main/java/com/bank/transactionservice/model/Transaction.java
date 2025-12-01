package com.bank.transactionservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    private String transactionId;
    private String type;              // "DEPOSIT", "WITHDRAW", "TRANSFER"
    private Double amount;
    private Instant timestamp;
    private String status;            // "SUCCESS", "FAILED"
    private String sourceAccount;
    private String destinationAccount;
}
