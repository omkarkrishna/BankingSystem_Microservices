package com.bank.notificationservice.dto;

import lombok.Data;

@Data
public class NotificationRequest {
    private String accountNumber;
    private String message;
}
