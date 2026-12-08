package com.practice.banking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.banking.dto.BatchTransferRequest;
import com.practice.banking.dto.CreateAccountRequest;
import com.practice.banking.dto.TransferRequest;
import com.practice.banking.service.AccountService;
import com.practice.banking.service.TransferService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("practice-issue")
class PracticeIssueTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferService transferService;

    @Test
    void issue1_negativeTransferAmountShouldBeRejected() throws Exception {
        createAccount("ISS1-SRC", "Issue1 Source", "1000.00");
        createAccount("ISS1-DST", "Issue1 Dest", "200.00");

        TransferRequest request = new TransferRequest();
        request.setFromAccountNumber("ISS1-SRC");
        request.setToAccountNumber("ISS1-DST");
        request.setAmount(new BigDecimal("-250.00"));
        request.setReferenceNote("Invalid negative transfer");

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(0, new BigDecimal("1000.00").compareTo(accountService.getAccount("ISS1-SRC").balance()));
        assertEquals(0, new BigDecimal("200.00").compareTo(accountService.getAccount("ISS1-DST").balance()));
    }

    @Test
    void issue3_batchTransferPartialFailureShouldNotRollBackValidTransfers() throws Exception {
        createAccount("ISS3-SRC-OK", "Issue3 Sender OK", "500.00");
        createAccount("ISS3-SRC-LOW", "Issue3 Sender Low", "50.00");
        createAccount("ISS3-DST", "Issue3 Receiver", "100.00");

        TransferRequest valid = new TransferRequest();
        valid.setFromAccountNumber("ISS3-SRC-OK");
        valid.setToAccountNumber("ISS3-DST");
        valid.setAmount(new BigDecimal("200.00"));
        valid.setReferenceNote("Valid item");

        TransferRequest insufficient = new TransferRequest();
        insufficient.setFromAccountNumber("ISS3-SRC-LOW");
        insufficient.setToAccountNumber("ISS3-DST");
        insufficient.setAmount(new BigDecimal("500.00"));
        insufficient.setReferenceNote("Insufficient funds item");

        BatchTransferRequest batch = new BatchTransferRequest();
        batch.setTransfers(List.of(valid, insufficient));

        mockMvc.perform(post("/api/transfers/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.succeeded").value(1))
                .andExpect(jsonPath("$.failed").value(1));

        assertEquals(0, new BigDecimal("300.00").compareTo(accountService.getAccount("ISS3-SRC-OK").balance()));
        assertEquals(0, new BigDecimal("300.00").compareTo(accountService.getAccount("ISS3-DST").balance()));
    }

    @Test
    void issue5_concurrentTransfersMustNotOverdrawOrLoseUpdates() throws Exception {
        createAccount("ISS5-SRC", "Issue5 Source", "1000.00");
        createAccount("ISS5-DST", "Issue5 Dest", "0.00");

        int threadCount = 10;
        BigDecimal transferAmount = new BigDecimal("250.00");
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger(0);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            futures.add(executor.submit(() -> {
                ready.countDown();
                start.await();
                try {
                    TransferRequest req = new TransferRequest();
                    req.setFromAccountNumber("ISS5-SRC");
                    req.setToAccountNumber("ISS5-DST");
                    req.setAmount(transferAmount);
                    req.setReferenceNote("Concurrent #" + index);
                    transferService.transfer(req);
                    succeeded.incrementAndGet();
                } catch (RuntimeException ignored) {
                    // Expected for transfers exceeding remaining balance or optimistic lock conflicts
                }
                return null;
            }));
        }

        ready.await();
        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        executor.shutdown();

        BigDecimal srcBalance = accountService.getAccount("ISS5-SRC").balance();
        BigDecimal dstBalance = accountService.getAccount("ISS5-DST").balance();

        assertTrue(srcBalance.compareTo(BigDecimal.ZERO) >= 0, "Source balance should never go negative: " + srcBalance);
        assertEquals(0, new BigDecimal("1000.00").compareTo(srcBalance.add(dstBalance)), "Total funds must be conserved");
        assertEquals(0, transferAmount.multiply(BigDecimal.valueOf(succeeded.get())).compareTo(dstBalance),
                "Destination balance must match exact number of succeeded transfers");
    }

    private void createAccount(String accountNumber, String ownerName, String balance) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountNumber(accountNumber);
        req.setOwnerName(ownerName);
        req.setInitialBalance(new BigDecimal(balance));
        accountService.createAccount(req);
    }
}
