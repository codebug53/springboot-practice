package com.practice.library.controller;

import com.practice.library.dto.BorrowRecordResponse;
import com.practice.library.dto.BorrowRequest;
import com.practice.library.dto.OverdueSweepResponse;
import com.practice.library.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowRecordResponse borrowBook(@Valid @RequestBody BorrowRequest request) {
        return borrowService.borrowBook(request);
    }

    @PostMapping("/{borrowId}/return")
    public BorrowRecordResponse returnBook(
            @PathVariable Long borrowId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate) {
        return borrowService.returnBook(borrowId, returnDate);
    }

    @PostMapping("/overdue/sweep")
    public OverdueSweepResponse sweepOverdueLoans(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate) {
        return borrowService.processOverdueLoans(asOfDate);
    }

    @GetMapping("/member/{memberId}")
    public List<BorrowRecordResponse> getMemberBorrows(@PathVariable Long memberId) {
        return borrowService.getMemberBorrows(memberId);
    }
}
