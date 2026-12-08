package com.practice.banking.dto;

import java.util.List;

public record BatchTransferResponse(
        int totalRequested,
        int succeeded,
        int failed,
        List<TransferResponse> results
) {
}
