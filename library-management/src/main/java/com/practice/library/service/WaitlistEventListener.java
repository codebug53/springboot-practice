package com.practice.library.service;

import com.practice.library.event.BookReturnedEvent;
import com.practice.library.model.Book;
import com.practice.library.model.WaitlistStatus;
import com.practice.library.repository.BookRepository;
import com.practice.library.repository.WaitlistEntryRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class WaitlistEventListener {

    private final BookRepository bookRepository;
    private final WaitlistEntryRepository waitlistEntryRepository;

    public WaitlistEventListener(
            BookRepository bookRepository,
            WaitlistEntryRepository waitlistEntryRepository) {
        this.bookRepository = bookRepository;
        this.waitlistEntryRepository = waitlistEntryRepository;
    }

    @Async
    @EventListener
    @Transactional
    public void handleBookReturned(BookReturnedEvent event) {
        Book book = bookRepository.findById(event.bookId()).orElse(null);
        if (book == null || book.getAvailableCopies() <= 0) {
            return;
        }

        waitlistEntryRepository
                .findFirstByBookIdAndStatusOrderByRequestedAtAsc(event.bookId(), WaitlistStatus.WAITING)
                .ifPresent(entry -> {
                    entry.setStatus(WaitlistStatus.READY_FOR_PICKUP);
                    entry.setNotifiedAt(Instant.now());
                    waitlistEntryRepository.save(entry);
                });
    }
}
