package com.practice.library.dto;

import com.practice.library.model.BorrowRecord;
import com.practice.library.model.BorrowStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BorrowRecordResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate borrowedDate,
        LocalDate dueDate,
        LocalDate returnedDate,
        BorrowStatus status,
        BigDecimal fineAmount
) {
    public static BorrowRecordResponse from(BorrowRecord record) {
        return new BorrowRecordResponse(
                record.getId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getMember().getId(),
                record.getMember().getFullName(),
                record.getBorrowedDate(),
                record.getDueDate(),
                record.getReturnedDate(),
                record.getStatus(),
                record.getFineAmount()
        );
    }
}
