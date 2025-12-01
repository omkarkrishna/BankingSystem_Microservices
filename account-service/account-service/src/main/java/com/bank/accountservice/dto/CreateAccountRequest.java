package com.bank.accountservice.dto;

import lombok.Data;

@Data
public class CreateAccountRequest {

    private String holderName;
    private Double balance;
}
