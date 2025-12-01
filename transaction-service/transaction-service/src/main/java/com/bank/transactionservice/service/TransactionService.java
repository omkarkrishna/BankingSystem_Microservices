package com.bank.transactionservice.service;

import com.bank.transactionservice.dto.DepositRequest;
import com.bank.transactionservice.dto.NotificationRequest;
import com.bank.transactionservice.dto.TransferRequest;
import com.bank.transactionservice.dto.WithdrawRequest;
import com.bank.transactionservice.model.Transaction;
import com.bank.transactionservice.repository.TransactionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;

    private static final String ACCOUNT_SERVICE = "http://ACCOUNT-SERVICE";
    private static final String NOTIFICATION_SERVICE = "http://NOTIFICATION-SERVICE";

    public TransactionService(TransactionRepository transactionRepository,
                              RestTemplate restTemplate) {
        this.transactionRepository = transactionRepository;
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "depositFallback")
    public Transaction deposit(DepositRequest request) {
        Double currentBalance = getAccountBalance(request.getAccountNumber());
        Double newBalance = currentBalance + request.getAmount();
        updateAccountBalance(request.getAccountNumber(), newBalance);

        Transaction txn = createTxn("DEPOSIT", request.getAmount(),
                request.getAccountNumber(), null, "SUCCESS");
        sendNotification(request.getAccountNumber(),
                "Deposit of " + request.getAmount() + " successful.");

        return txn;
    }

    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "withdrawFallback")
    public Transaction withdraw(WithdrawRequest request) {
        Double currentBalance = getAccountBalance(request.getAccountNumber());
        if (currentBalance < request.getAmount()) {
            return createTxn("WITHDRAW", request.getAmount(),
                    request.getAccountNumber(), null, "FAILED");
        }
        Double newBalance = currentBalance - request.getAmount();
        updateAccountBalance(request.getAccountNumber(), newBalance);

        Transaction txn = createTxn("WITHDRAW", request.getAmount(),
                request.getAccountNumber(), null, "SUCCESS");
        sendNotification(request.getAccountNumber(),
                "Withdrawal of " + request.getAmount() + " successful.");

        return txn;
    }

    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "transferFallback")
    public Transaction transfer(TransferRequest request) {
        Double sourceBalance = getAccountBalance(request.getSourceAccount());
        if (sourceBalance < request.getAmount()) {
            return createTxn("TRANSFER", request.getAmount(),
                    request.getSourceAccount(), request.getDestinationAccount(), "FAILED");
        }

        updateAccountBalance(request.getSourceAccount(),
                sourceBalance - request.getAmount());

        Double destBalance = getAccountBalance(request.getDestinationAccount());
        updateAccountBalance(request.getDestinationAccount(),
                destBalance + request.getAmount());

        Transaction txn = createTxn("TRANSFER", request.getAmount(),
                request.getSourceAccount(), request.getDestinationAccount(), "SUCCESS");

        sendNotification(request.getSourceAccount(),
                "Transfer of " + request.getAmount() + " to " +
                        request.getDestinationAccount() + " successful.");

        return txn;
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        return transactionRepository
                .findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    /* --- Internal helpers --- */

    private Transaction createTxn(String type, Double amount,
                                  String source, String dest, String status) {
        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + Instant.now().toEpochMilli() + "-" + UUID.randomUUID());
        txn.setType(type);
        txn.setAmount(amount);
        txn.setSourceAccount(source);
        txn.setDestinationAccount(dest);
        txn.setStatus(status);
        txn.setTimestamp(Instant.now());
        log.info("Saving transaction {}", txn.getTransactionId());
        return transactionRepository.save(txn);
    }

    private Double getAccountBalance(String accountNumber) {
        String url = ACCOUNT_SERVICE + "/api/accounts/" + accountNumber;
        var account = restTemplate.getForObject(url, java.util.Map.class);
        return ((Number) account.get("balance")).doubleValue();
    }

    private void updateAccountBalance(String accountNumber, Double newBalance) {
        String url = ACCOUNT_SERVICE + "/api/accounts/" + accountNumber + "/balance?balance=" + newBalance;
        restTemplate.put(url, null);
    }

    @CircuitBreaker(name = "notificationServiceCB", fallbackMethod = "notificationFallback")
    public void sendNotification(String accountNumber, String message) {
        String url = NOTIFICATION_SERVICE + "/api/notifications/send";
        restTemplate.postForObject(url,
                new NotificationRequest(accountNumber, message),
                Void.class);
    }

    /* --- Circuit breaker fallbacks --- */

    public Transaction depositFallback(DepositRequest request, Throwable t) {
        log.error("Deposit failed due to Account Service issue: {}", t.getMessage());
        return createTxn("DEPOSIT", request.getAmount(),
                request.getAccountNumber(), null, "FAILED");
    }

    public Transaction withdrawFallback(WithdrawRequest request, Throwable t) {
        log.error("Withdraw failed due to Account Service issue: {}", t.getMessage());
        return createTxn("WITHDRAW", request.getAmount(),
                request.getAccountNumber(), null, "FAILED");
    }

    public Transaction transferFallback(TransferRequest request, Throwable t) {
        log.error("Transfer failed due to Account Service issue: {}", t.getMessage());
        return createTxn("TRANSFER", request.getAmount(),
                request.getSourceAccount(), request.getDestinationAccount(), "FAILED");
    }

    public void notificationFallback(String accountNumber, String message, Throwable t) {
        log.error("Notification Service unavailable for account {}: {}", accountNumber, t.getMessage());
    }
}
