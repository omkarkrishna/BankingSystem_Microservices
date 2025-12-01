package com.bank.accountservice.service;

import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.model.Account;
import com.bank.accountservice.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account createAccount(CreateAccountRequest request) {

        Account account = new Account();

        account.setAccountNumber(generateAccountNumber(request.getHolderName()));
        account.setHolderName(request.getHolderName());
        account.setCreatedAt(Instant.now());
        account.setStatus("ACTIVE");

        if (request.getBalance() == null) {
            account.setBalance(0.0);
        } else {
            account.setBalance(request.getBalance());
        }

        log.info("Creating account {} for holder {}", account.getAccountNumber(), account.getHolderName());
        return accountRepository.save(account);
    }

    public Account getByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account updateBalance(String accountNumber, Double newBalance) {
        Account acc = getByAccountNumber(accountNumber);
        acc.setBalance(newBalance);
        return accountRepository.save(acc);
    }

    public Account updateStatus(String accountNumber, String status) {
        Account acc = getByAccountNumber(accountNumber);
        acc.setStatus(status);
        return accountRepository.save(acc);
    }

    public void deleteByAccountNumber(String accountNumber) {
        Account acc = getByAccountNumber(accountNumber);
        accountRepository.delete(acc);
    }

    private String generateAccountNumber(String holderName) {
        String prefix = holderName.length() >= 3
                ? holderName.substring(0, 3).toUpperCase()
                : holderName.toUpperCase();

        int randomDigits = ThreadLocalRandom.current().nextInt(1000, 9999);

        return prefix + randomDigits;
    }
}
