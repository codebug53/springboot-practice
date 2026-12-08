package com.practice.library.config;

import com.practice.library.model.Book;
import com.practice.library.model.BorrowRecord;
import com.practice.library.model.BorrowStatus;
import com.practice.library.model.Member;
import com.practice.library.model.WaitlistEntry;
import com.practice.library.repository.BookRepository;
import com.practice.library.repository.BorrowRecordRepository;
import com.practice.library.repository.MemberRepository;
import com.practice.library.repository.WaitlistEntryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final WaitlistEntryRepository waitlistEntryRepository;

    public DataSeeder(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            BorrowRecordRepository borrowRecordRepository,
            WaitlistEntryRepository waitlistEntryRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.borrowRecordRepository = borrowRecordRepository;
        this.waitlistEntryRepository = waitlistEntryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (bookRepository.count() > 0 || memberRepository.count() > 0) {
            return;
        }

        Book effectiveJava = new Book("978-0134685991", "Effective Java", "Joshua Bloch", 3);
        effectiveJava.setAvailableCopies(2);

        Book designingData = new Book("978-1449373320", "Designing Data-Intensive Applications", "Martin Kleppmann", 1);
        designingData.setAvailableCopies(0);

        Book springStartHere = new Book("978-1617298691", "Spring Start Here", "Laurentiu Spilca", 2);
        springStartHere.setAvailableCopies(1);

        Book refactoring = new Book("978-0134757599", "Refactoring", "Martin Fowler", 4);

        bookRepository.saveAll(List.of(effectiveJava, designingData, springStartHere, refactoring));

        Member maya = new Member("Maya Lin", "maya.lin@example.com");
        Member liam = new Member("Liam Carter", "liam.carter@example.com");
        Member zara = new Member("Zara Khan", "zara.khan@example.com");

        memberRepository.saveAll(List.of(maya, liam, zara));

        LocalDate today = LocalDate.now();

        BorrowRecord activeOnTime = new BorrowRecord(
                effectiveJava,
                maya,
                today.minusDays(3),
                today.plusDays(11)
        );

        BorrowRecord pastDueWaitlistedBook = new BorrowRecord(
                designingData,
                liam,
                today.minusDays(20),
                today.minusDays(6)
        );

        BorrowRecord pastDueSecondBook = new BorrowRecord(
                springStartHere,
                zara,
                today.minusDays(18),
                today.minusDays(4)
        );

        BorrowRecord completedHistory = new BorrowRecord(
                refactoring,
                maya,
                today.minusDays(30),
                today.minusDays(16)
        );
        completedHistory.setReturnedDate(today.minusDays(18));
        completedHistory.setFineAmount(BigDecimal.ZERO);
        completedHistory.setStatus(BorrowStatus.RETURNED);

        borrowRecordRepository.saveAll(List.of(
                activeOnTime,
                pastDueWaitlistedBook,
                pastDueSecondBook,
                completedHistory
        ));

        waitlistEntryRepository.save(new WaitlistEntry(designingData, zara));
    }
}
