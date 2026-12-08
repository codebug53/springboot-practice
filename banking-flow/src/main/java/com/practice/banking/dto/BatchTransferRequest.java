package com.practice.banking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class BatchTransferRequest {

    @NotEmpty(message = "Batch must contain at least one transfer")
    @Valid
    private List<TransferRequest> transfers;

    public List<TransferRequest> getTransfers() {
        return transfers;
    }

    public void setTransfers(List<TransferRequest> transfers) {
        this.transfers = transfers;
    }
}
