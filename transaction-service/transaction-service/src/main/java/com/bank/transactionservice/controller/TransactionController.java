package com.bank.transactionservice.controller;

import com.bank.transactionservice.dto.DepositRequest;
import com.bank.transactionservice.dto.TransferRequest;
import com.bank.transactionservice.dto.WithdrawRequest;
import com.bank.transactionservice.model.Transaction;
import com.bank.transactionservice.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public Transaction deposit(@RequestBody DepositRequest request) {
        return transactionService.deposit(request);
    }

    @PostMapping("/withdraw")
    public Transaction withdraw(@RequestBody WithdrawRequest request) {
        return transactionService.withdraw(request);
    }

    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody TransferRequest request) {
        return transactionService.transfer(request);
    }

    @GetMapping("/account/{accountNumber}")
    public List<Transaction> getForAccount(@PathVariable String accountNumber) {
        return transactionService.getTransactionsForAccount(accountNumber);
    }
}
