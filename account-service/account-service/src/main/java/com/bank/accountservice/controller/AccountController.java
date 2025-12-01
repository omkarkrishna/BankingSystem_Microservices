package com.bank.accountservice.controller;

import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.model.Account;
import com.bank.accountservice.service.AccountService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public Account create(@RequestBody CreateAccountRequest request) {
        return accountService.createAccount(request);
    }

    @GetMapping("/{accountNumber}")
    public Account get(@PathVariable String accountNumber) {
        return accountService.getByAccountNumber(accountNumber);
    }

    @PutMapping("/{accountNumber}/balance")
    public Account updateBalance(@PathVariable String accountNumber,
                                 @RequestParam Double balance) {
        return accountService.updateBalance(accountNumber, balance);
    }

    @PutMapping("/{accountNumber}/status")
    public Account updateStatus(@PathVariable String accountNumber,
                                @RequestParam String status) {
        return accountService.updateStatus(accountNumber, status);
    }

    @DeleteMapping("/{accountNumber}")
    public void delete(@PathVariable String accountNumber) {
        accountService.deleteByAccountNumber(accountNumber);
    }
}
