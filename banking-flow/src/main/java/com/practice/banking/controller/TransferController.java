package com.practice.banking.controller;

import com.practice.banking.dto.BatchTransferRequest;
import com.practice.banking.dto.BatchTransferResponse;
import com.practice.banking.dto.TransferRequest;
import com.practice.banking.dto.TransferResponse;
import com.practice.banking.service.BatchTransferService;
import com.practice.banking.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;
    private final BatchTransferService batchTransferService;

    public TransferController(
            TransferService transferService,
            BatchTransferService batchTransferService) {
        this.transferService = transferService;
        this.batchTransferService = batchTransferService;
    }

    @PostMapping
    public TransferResponse transfer(@RequestBody TransferRequest request) {
        return transferService.transfer(request);
    }

    @PostMapping("/batch")
    public BatchTransferResponse batchTransfer(@Valid @RequestBody BatchTransferRequest request) {
        return batchTransferService.processBatch(request);
    }
}
