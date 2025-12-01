package com.bank.accountservice.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "accounts")
public class Account {

    @Id
    private String id;

    private String accountNumber;
    private String holderName;
    private Double balance;
    private String status;
    private Instant createdAt;
}
