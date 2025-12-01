package com.bank.transactionservice.service;

import com.bank.transactionservice.dto.DepositRequest;
import com.bank.transactionservice.model.Transaction;
import com.bank.transactionservice.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void deposit_success_updatesBalanceAndSavesTransaction() {
        String accountNumber = "RAV4821";
        double initialBalance = 1000.0;
        double depositAmount = 500.0;

        Map<String, Object> accountMap = new HashMap<>();
        accountMap.put("balance", initialBalance);

        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenReturn(accountMap);

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepositRequest request = new DepositRequest();
        request.setAccountNumber(accountNumber);
        request.setAmount(depositAmount);

        Transaction result = transactionService.deposit(request);

        assertNotNull(result);
        assertEquals("DEPOSIT", result.getType());
        assertEquals(depositAmount, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals(accountNumber, result.getSourceAccount());
        assertNotNull(result.getTransactionId());
        assertNotNull(result.getTimestamp());

        verify(restTemplate, times(1))
                .getForObject(contains("/api/accounts/" + accountNumber), eq(Map.class));

        verify(restTemplate, times(1))
                .put(contains("/api/accounts/" + accountNumber + "/balance"), isNull());

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(1)).save(captor.capture());
        Transaction saved = captor.getValue();
        assertEquals("DEPOSIT", saved.getType());
        assertEquals("SUCCESS", saved.getStatus());
    }
}
