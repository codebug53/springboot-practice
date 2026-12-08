package com.practice.library.dto;

import java.util.List;

public record OverdueSweepResponse(
        int markedOverdueInStore,
        int overdueLoansProcessed,
        List<BorrowRecordResponse> overdueLoans
) {
}
