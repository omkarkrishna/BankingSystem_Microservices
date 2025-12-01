package com.bank.accountservice.service;

import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.model.Account;
import com.bank.accountservice.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void createAccount_generatesAccountNumberAndSaves() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setHolderName("Ravi");
        request.setBalance(1000.0);

        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.createAccount(request);

        assertNotNull(result);
        assertEquals("Ravi", result.getHolderName());
        assertEquals(1000.0, result.getBalance());
        assertEquals("ACTIVE", result.getStatus());
        assertNotNull(result.getCreatedAt());

        assertNotNull(result.getAccountNumber());
        assertTrue(result.getAccountNumber().startsWith("RAV"));
        assertEquals(7, result.getAccountNumber().length());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void getByAccountNumber_returnsAccount() {
        Account account = new Account();
        account.setAccountNumber("RAV1234");
        account.setHolderName("Ravi");

        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(account));

        Account result = accountService.getByAccountNumber("RAV1234");

        assertNotNull(result);
        assertEquals("RAV1234", result.getAccountNumber());
        assertEquals("Ravi", result.getHolderName());
        verify(accountRepository, times(1)).findByAccountNumber("RAV1234");
    }

    @Test
    void deleteByAccountNumber_deletesAccount() {
        Account account = new Account();
        account.setAccountNumber("RAV1234");

        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(account));

        accountService.deleteByAccountNumber("RAV1234");

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository, times(1)).delete(captor.capture());
        assertEquals("RAV1234", captor.getValue().getAccountNumber());
    }
}
