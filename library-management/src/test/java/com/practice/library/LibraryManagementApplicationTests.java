package com.practice.library;

import com.practice.library.dto.*;
import com.practice.library.model.BorrowStatus;
import com.practice.library.service.BookService;
import com.practice.library.service.BorrowService;
import com.practice.library.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class LibraryManagementApplicationTests {

    @Autowired
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private BorrowService borrowService;

    @Test
    void contextLoadsAndOnTimeBorrowReturnWorks() {
        CreateBookRequest bookReq = new CreateBookRequest();
        bookReq.setIsbn("978-0132350884");
        bookReq.setTitle("Clean Code");
        bookReq.setAuthor("Robert C. Martin");
        bookReq.setTotalCopies(2);
        BookResponse book = bookService.addBook(bookReq);

        CreateMemberRequest memberReq = new CreateMemberRequest();
        memberReq.setFullName("Jane Doe");
        memberReq.setEmail("jane.doe@example.com");
        MemberResponse member = memberService.registerMember(memberReq);

        BorrowRequest borrowReq = new BorrowRequest();
        borrowReq.setBookId(book.id());
        borrowReq.setMemberId(member.id());
        borrowReq.setLoanDays(14);
        borrowReq.setBorrowDate(LocalDate.of(2026, 1, 1));
        BorrowRecordResponse borrow = borrowService.borrowBook(borrowReq);

        assertEquals(1, bookService.getBook(book.id()).availableCopies());

        BorrowRecordResponse returned = borrowService.returnBook(borrow.id(), LocalDate.of(2026, 1, 10));
        assertEquals(BorrowStatus.RETURNED, returned.status());
        assertEquals(2, bookService.getBook(book.id()).availableCopies());
    }
}
