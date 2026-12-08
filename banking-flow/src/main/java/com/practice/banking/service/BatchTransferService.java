package com.practice.banking.service;

import com.practice.banking.dto.BatchTransferRequest;
import com.practice.banking.dto.BatchTransferResponse;
import com.practice.banking.dto.TransferRequest;
import com.practice.banking.dto.TransferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BatchTransferService {

    private final TransferService transferService;

    public BatchTransferService(TransferService transferService) {
        this.transferService = transferService;
    }

    @Transactional
    public BatchTransferResponse processBatch(BatchTransferRequest request) {
        List<TransferResponse> results = new ArrayList<>();
        int succeeded = 0;
        int failed = 0;

        for (TransferRequest item : request.getTransfers()) {
            try {
                TransferResponse response = this.executeSingleTransfer(item);
                results.add(response);
                succeeded++;
            } catch (RuntimeException ex) {
                failed++;
                results.add(TransferResponse.failed(
                        item.getFromAccountNumber(),
                        item.getToAccountNumber(),
                        item.getAmount(),
                        ex.getMessage()
                ));
            }
        }

        return new BatchTransferResponse(request.getTransfers().size(), succeeded, failed, results);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public TransferResponse executeSingleTransfer(TransferRequest item) {
        return transferService.transfer(item);
    }
}
