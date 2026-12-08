package com.practice.library.service;

import com.practice.library.dto.WaitlistEntryResponse;
import com.practice.library.dto.WaitlistRequest;
import com.practice.library.exception.BusinessRuleException;
import com.practice.library.exception.ResourceNotFoundException;
import com.practice.library.model.Book;
import com.practice.library.model.Member;
import com.practice.library.model.WaitlistEntry;
import com.practice.library.model.WaitlistStatus;
import com.practice.library.repository.BookRepository;
import com.practice.library.repository.MemberRepository;
import com.practice.library.repository.WaitlistEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WaitlistService {

    private final WaitlistEntryRepository waitlistEntryRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public WaitlistService(
            WaitlistEntryRepository waitlistEntryRepository,
            BookRepository bookRepository,
            MemberRepository memberRepository) {
        this.waitlistEntryRepository = waitlistEntryRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public WaitlistEntryResponse joinWaitlist(WaitlistRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.getBookId()));
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.getMemberId()));

        if (book.getAvailableCopies() > 0) {
            throw new BusinessRuleException("Copies are available; borrow the book directly instead of joining waitlist");
        }
        if (waitlistEntryRepository.existsByBookIdAndMemberIdAndStatus(
                book.getId(), member.getId(), WaitlistStatus.WAITING)) {
            throw new BusinessRuleException("Member is already waiting for this book");
        }

        WaitlistEntry saved = waitlistEntryRepository.save(new WaitlistEntry(book, member));
        return WaitlistEntryResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntryResponse> getBookWaitlist(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return waitlistEntryRepository.findByBookIdOrderByRequestedAtAsc(bookId).stream()
                .map(WaitlistEntryResponse::from)
                .toList();
    }
}
