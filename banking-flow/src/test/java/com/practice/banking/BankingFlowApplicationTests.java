package com.practice.banking;

import com.practice.banking.dto.CreateAccountRequest;
import com.practice.banking.dto.TransferRequest;
import com.practice.banking.dto.TransferResponse;
import com.practice.banking.model.TransferStatus;
import com.practice.banking.service.AccountService;
import com.practice.banking.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BankingFlowApplicationTests {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferService transferService;

    @Test
    void contextLoadsAndBasicTransferSucceeds() {
        CreateAccountRequest acc1 = new CreateAccountRequest();
        acc1.setAccountNumber("ACC-TEST-1");
        acc1.setOwnerName("Alice");
        acc1.setInitialBalance(new BigDecimal("500.00"));
        accountService.createAccount(acc1);

        CreateAccountRequest acc2 = new CreateAccountRequest();
        acc2.setAccountNumber("ACC-TEST-2");
        acc2.setOwnerName("Bob");
        acc2.setInitialBalance(new BigDecimal("100.00"));
        accountService.createAccount(acc2);

        TransferRequest transfer = new TransferRequest();
        transfer.setFromAccountNumber("ACC-TEST-1");
        transfer.setToAccountNumber("ACC-TEST-2");
        transfer.setAmount(new BigDecimal("150.00"));
        transfer.setReferenceNote("Smoke test");

        TransferResponse response = transferService.transfer(transfer);
        assertEquals(TransferStatus.COMPLETED, response.status());
        assertEquals(0, new BigDecimal("350.00").compareTo(accountService.getAccount("ACC-TEST-1").balance()));
        assertEquals(0, new BigDecimal("250.00").compareTo(accountService.getAccount("ACC-TEST-2").balance()));
    }
}
