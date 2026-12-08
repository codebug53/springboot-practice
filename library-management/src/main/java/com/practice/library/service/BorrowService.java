package com.practice.library.service;

import com.practice.library.dto.BorrowRecordResponse;
import com.practice.library.dto.BorrowRequest;
import com.practice.library.dto.OverdueSweepResponse;
import com.practice.library.event.BookReturnedEvent;
import com.practice.library.exception.BusinessRuleException;
import com.practice.library.exception.ResourceNotFoundException;
import com.practice.library.model.Book;
import com.practice.library.model.BorrowRecord;
import com.practice.library.model.BorrowStatus;
import com.practice.library.model.Member;
import com.practice.library.repository.BookRepository;
import com.practice.library.repository.BorrowRecordRepository;
import com.practice.library.repository.MemberRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BorrowService {

    private static final int MAX_ACTIVE_BORROWS = 5;
    private static final BigDecimal DAILY_FINE_RATE = new BigDecimal("2.50");

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BorrowService(
            BorrowRecordRepository borrowRecordRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository,
            ApplicationEventPublisher eventPublisher) {
        this.borrowRecordRepository = borrowRecordRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public BorrowRecordResponse borrowBook(BorrowRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.getBookId()));

        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.getMemberId()));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No copies currently available for book: " + book.getTitle());
        }

        long activeBorrows = borrowRecordRepository.countByMemberIdAndStatusIn(
                member.getId(),
                List.of(BorrowStatus.BORROWED, BorrowStatus.OVERDUE)
        );
        if (activeBorrows >= MAX_ACTIVE_BORROWS) {
            throw new BusinessRuleException("Member has reached maximum active borrow limit");
        }

        LocalDate borrowDate = request.getBorrowDate() != null ? request.getBorrowDate() : LocalDate.now();
        int days = request.getLoanDays() != null ? request.getLoanDays() : 14;
        LocalDate dueDate = borrowDate.plusDays(days);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BorrowRecord saved = borrowRecordRepository.save(new BorrowRecord(book, member, borrowDate, dueDate));
        return BorrowRecordResponse.from(saved);
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long borrowId, LocalDate returnDate) {
        BorrowRecord record = borrowRecordRepository.findById(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found: " + borrowId));

        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessRuleException("Book has already been returned for borrow record: " + borrowId);
        }

        LocalDate effectiveReturnDate = returnDate != null ? returnDate : LocalDate.now();
        long overdueDays = ChronoUnit.DAYS.between(effectiveReturnDate, record.getDueDate());
        BigDecimal fine = BigDecimal.ZERO;
        if (overdueDays > 0) {
            fine = DAILY_FINE_RATE.multiply(BigDecimal.valueOf(overdueDays));
        }

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        eventPublisher.publishEvent(new BookReturnedEvent(book.getId()));

        record.setReturnedDate(effectiveReturnDate);
        record.setFineAmount(fine);
        record.setStatus(BorrowStatus.RETURNED);
        BorrowRecord updated = borrowRecordRepository.save(record);

        return BorrowRecordResponse.from(updated);
    }

    @Transactional
    public OverdueSweepResponse processOverdueLoans(LocalDate asOfDate) {
        LocalDate effectiveDate = asOfDate != null ? asOfDate : LocalDate.now();
        List<BorrowRecord> activeLoans = borrowRecordRepository.findByStatus(BorrowStatus.BORROWED);

        int updatedInStore = borrowRecordRepository.markOverdueRecords(
                BorrowStatus.BORROWED,
                BorrowStatus.OVERDUE,
                effectiveDate
        );

        List<Long> checkedIds = activeLoans.stream().map(BorrowRecord::getId).toList();
        List<BorrowRecordResponse> overdueLoans = checkedIds.isEmpty()
                ? List.of()
                : borrowRecordRepository.findByIdIn(checkedIds).stream()
                        .filter(record -> record.getStatus() == BorrowStatus.OVERDUE)
                        .map(BorrowRecordResponse::from)
                        .toList();

        return new OverdueSweepResponse(updatedInStore, overdueLoans.size(), overdueLoans);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getMemberBorrows(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found: " + memberId);
        }
        return borrowRecordRepository.findByMemberId(memberId).stream()
                .map(BorrowRecordResponse::from)
                .toList();
    }
}
