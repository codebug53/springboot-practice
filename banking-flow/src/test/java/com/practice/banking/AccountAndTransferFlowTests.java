package com.practice.banking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.banking.dto.BatchTransferRequest;
import com.practice.banking.dto.CreateAccountRequest;
import com.practice.banking.dto.TransferRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccountAndTransferFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void seededAccountsAreAvailableOnStartup() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(4)))
                .andExpect(jsonPath("$[*].accountNumber", hasItem("ACC-1001")))
                .andExpect(jsonPath("$[*].accountNumber", hasItem("ACC-1004")));
    }

    @Test
    void createDepositWithdrawAndHistoryWork() throws Exception {
        CreateAccountRequest createReq = new CreateAccountRequest();
        createReq.setAccountNumber("ACC-FLOW-1");
        createReq.setOwnerName("Flow User");
        createReq.setInitialBalance(new BigDecimal("300.00"));

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC-FLOW-1"))
                .andExpect(jsonPath("$.balance").value(300.00));

        mockMvc.perform(post("/api/accounts/ACC-FLOW-1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", new BigDecimal("150.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(450.00));

        mockMvc.perform(post("/api/accounts/ACC-FLOW-1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", new BigDecimal("50.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(400.00));

        mockMvc.perform(post("/api/accounts/ACC-FLOW-1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", new BigDecimal("999.00")))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/accounts/ACC-FLOW-1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void validBatchTransferCompletesAllTransfers() throws Exception {
        createAccount("ACC-BATCH-OK-1", "Batch Sender", "600.00");
        createAccount("ACC-BATCH-OK-2", "Batch Receiver 1", "100.00");
        createAccount("ACC-BATCH-OK-3", "Batch Receiver 2", "100.00");

        TransferRequest t1 = new TransferRequest();
        t1.setFromAccountNumber("ACC-BATCH-OK-1");
        t1.setToAccountNumber("ACC-BATCH-OK-2");
        t1.setAmount(new BigDecimal("150.00"));
        t1.setReferenceNote("Invoice 1");

        TransferRequest t2 = new TransferRequest();
        t2.setFromAccountNumber("ACC-BATCH-OK-1");
        t2.setToAccountNumber("ACC-BATCH-OK-3");
        t2.setAmount(new BigDecimal("200.00"));
        t2.setReferenceNote("Invoice 2");

        BatchTransferRequest batch = new BatchTransferRequest();
        batch.setTransfers(List.of(t1, t2));

        mockMvc.perform(post("/api/transfers/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(batch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRequested").value(2))
                .andExpect(jsonPath("$.succeeded").value(2))
                .andExpect(jsonPath("$.failed").value(0));
    }

    private void createAccount(String accountNumber, String ownerName, String balance) throws Exception {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountNumber(accountNumber);
        req.setOwnerName(ownerName);
        req.setInitialBalance(new BigDecimal(balance));

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }
}
