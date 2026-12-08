package com.practice.library;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.library.dto.BookResponse;
import com.practice.library.dto.BorrowRequest;
import com.practice.library.dto.CreateBookRequest;
import com.practice.library.dto.CreateMemberRequest;
import com.practice.library.dto.MemberResponse;
import com.practice.library.dto.WaitlistRequest;
import com.practice.library.service.BookService;
import com.practice.library.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LibraryFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @Test
    void seededBooksAndMembersArePresentOnStartup() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(4)))
                .andExpect(jsonPath("$[*].title", hasItem("Effective Java")))
                .andExpect(jsonPath("$[*].title", hasItem("Designing Data-Intensive Applications")));

        mockMvc.perform(get("/api/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$[*].email", hasItem("maya.lin@example.com")));
    }

    @Test
    void searchBorrowAndWaitlistValidationWork() throws Exception {
        CreateBookRequest bookReq = new CreateBookRequest();
        bookReq.setIsbn("978-0321125217");
        bookReq.setTitle("Domain-Driven Design");
        bookReq.setAuthor("Eric Evans");
        bookReq.setTotalCopies(1);
        BookResponse book = bookService.addBook(bookReq);

        mockMvc.perform(get("/api/books").param("query", "domain"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].isbn", hasItem("978-0321125217")));

        CreateMemberRequest m1Req = new CreateMemberRequest();
        m1Req.setFullName("Flow Borrower");
        m1Req.setEmail("flow.borrower@example.com");
        MemberResponse m1 = memberService.registerMember(m1Req);

        CreateMemberRequest m2Req = new CreateMemberRequest();
        m2Req.setFullName("Flow Waitlister");
        m2Req.setEmail("flow.waitlister@example.com");
        MemberResponse m2 = memberService.registerMember(m2Req);

        // Cannot join waitlist while copies are available
        WaitlistRequest earlyWait = new WaitlistRequest();
        earlyWait.setBookId(book.id());
        earlyWait.setMemberId(m2.id());
        mockMvc.perform(post("/api/waitlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(earlyWait)))
                .andExpect(status().isBadRequest());

        // Borrow the single available copy
        BorrowRequest borrowReq = new BorrowRequest();
        borrowReq.setBookId(book.id());
        borrowReq.setMemberId(m1.id());
        borrowReq.setBorrowDate(LocalDate.of(2026, 2, 1));
        borrowReq.setLoanDays(14);
        mockMvc.perform(post("/api/borrows")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BORROWED"));

        // Borrowing when 0 copies left fails
        BorrowRequest secondBorrow = new BorrowRequest();
        secondBorrow.setBookId(book.id());
        secondBorrow.setMemberId(m2.id());
        mockMvc.perform(post("/api/borrows")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondBorrow)))
                .andExpect(status().isBadRequest());

        // Waitlist succeeds now that 0 copies remain
        mockMvc.perform(post("/api/waitlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(earlyWait)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }
}
