package com.practice.library;

import com.practice.library.dto.BookResponse;
import com.practice.library.dto.BorrowRecordResponse;
import com.practice.library.dto.BorrowRequest;
import com.practice.library.dto.CreateBookRequest;
import com.practice.library.dto.CreateMemberRequest;
import com.practice.library.dto.MemberResponse;
import com.practice.library.dto.WaitlistEntryResponse;
import com.practice.library.dto.WaitlistRequest;
import com.practice.library.model.WaitlistStatus;
import com.practice.library.service.BookService;
import com.practice.library.service.BorrowService;
import com.practice.library.service.MemberService;
import com.practice.library.service.WaitlistService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private WaitlistService waitlistService;

    @Test
    void issue2_overdueBookReturnShouldAssessDailyFine() throws Exception {
        BookResponse book = createBook("978-0000000002", "Issue 2 Book", "Author A", 1);
        MemberResponse member = createMember("Issue Two", "issue2@example.com");

        BorrowRequest borrowReq = new BorrowRequest();
        borrowReq.setBookId(book.id());
        borrowReq.setMemberId(member.id());
        borrowReq.setBorrowDate(LocalDate.of(2026, 1, 1));
        borrowReq.setLoanDays(7); // due 2026-01-08

        BorrowRecordResponse borrowed = borrowService.borrowBook(borrowReq);

        // Returned 5 days late -> expected fine = 5 * 2.50 = 12.50
        mockMvc.perform(post("/api/borrows/{borrowId}/return", borrowed.id())
                        .param("returnDate", "2026-01-13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.fineAmount").value(12.50));
    }

    @Test
    void issue4_overdueSweepShouldReturnMarkedOverdueLoans() throws Exception {
        BookResponse book = createBook("978-0000000004", "Issue 4 Book", "Author B", 2);
        MemberResponse member = createMember("Issue Four", "issue4@example.com");

        BorrowRequest borrowReq = new BorrowRequest();
        borrowReq.setBookId(book.id());
        borrowReq.setMemberId(member.id());
        borrowReq.setBorrowDate(LocalDate.of(2026, 1, 1));
        borrowReq.setLoanDays(5); // due 2026-01-06

        BorrowRecordResponse borrowed = borrowService.borrowBook(borrowReq);

        mockMvc.perform(post("/api/borrows/overdue/sweep")
                        .param("asOfDate", "2026-01-20")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedOverdueInStore", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.overdueLoansProcessed", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.overdueLoans[*].id", hasItem(borrowed.id().intValue())));
    }

    @Test
    void issue6_returningLastCopyShouldPromoteEarliestWaitlistedMember() throws Exception {
        MemberResponse borrower = createMember("Issue Six Borrower", "issue6.borrower@example.com");
        MemberResponse waiter = createMember("Issue Six Waiter", "issue6.waiter@example.com");

        for (int attempt = 1; attempt <= 3; attempt++) {
            BookResponse book = createBook(
                    "978-000000060" + attempt,
                    "Issue 6 Book " + attempt,
                    "Author C",
                    1
            );

            BorrowRequest borrowReq = new BorrowRequest();
            borrowReq.setBookId(book.id());
            borrowReq.setMemberId(borrower.id());
            borrowReq.setBorrowDate(LocalDate.now().minusDays(2));
            borrowReq.setLoanDays(7);
            BorrowRecordResponse borrow = borrowService.borrowBook(borrowReq);

            WaitlistRequest waitReq = new WaitlistRequest();
            waitReq.setBookId(book.id());
            waitReq.setMemberId(waiter.id());
            waitlistService.joinWaitlist(waitReq);

            mockMvc.perform(post("/api/borrows/{borrowId}/return", borrow.id()))
                    .andExpect(status().isOk());

            WaitlistEntryResponse promoted = awaitWaitlistPromotion(book.id(), 1500);
            assertEquals(WaitlistStatus.READY_FOR_PICKUP, promoted.status(),
                    "Waitlisted member should be promoted on attempt " + attempt);
            assertNotNull(promoted.notifiedAt());
        }
    }

    private WaitlistEntryResponse awaitWaitlistPromotion(Long bookId, long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        WaitlistEntryResponse latest = null;
        while (System.currentTimeMillis() < deadline) {
            List<WaitlistEntryResponse> entries = waitlistService.getBookWaitlist(bookId);
            latest = entries.get(0);
            if (latest.status() == WaitlistStatus.READY_FOR_PICKUP) {
                return latest;
            }
            Thread.sleep(50);
        }
        return latest;
    }

    private BookResponse createBook(String isbn, String title, String author, int copies) {
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn(isbn);
        req.setTitle(title);
        req.setAuthor(author);
        req.setTotalCopies(copies);
        return bookService.addBook(req);
    }

    private MemberResponse createMember(String fullName, String email) {
        CreateMemberRequest req = new CreateMemberRequest();
        req.setFullName(fullName);
        req.setEmail(email);
        return memberService.registerMember(req);
    }
}
