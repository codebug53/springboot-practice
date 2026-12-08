package com.practice.library.repository;

import com.practice.library.model.WaitlistEntry;
import com.practice.library.model.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntry, Long> {

    Optional<WaitlistEntry> findFirstByBookIdAndStatusOrderByRequestedAtAsc(Long bookId, WaitlistStatus status);

    List<WaitlistEntry> findByBookIdOrderByRequestedAtAsc(Long bookId);

    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, WaitlistStatus status);
}
