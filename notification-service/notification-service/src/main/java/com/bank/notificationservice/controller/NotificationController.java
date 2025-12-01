package com.bank.notificationservice.controller;

import com.bank.notificationservice.dto.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/send")
    public void send(@RequestBody NotificationRequest request) {
        // Simulate email/log
        log.info("Sending notification to {}: {}",
                request.getAccountNumber(), request.getMessage());
        System.out.println("Notification: " + request.getMessage() +
                " for account " + request.getAccountNumber());
    }
}
