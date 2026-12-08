package com.practice.library.repository;

import com.practice.library.model.BorrowRecord;
import com.practice.library.model.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByMemberId(Long memberId);

    List<BorrowRecord> findByStatus(BorrowStatus status);

    List<BorrowRecord> findByIdIn(Collection<Long> ids);

    long countByMemberIdAndStatusIn(Long memberId, Collection<BorrowStatus> statuses);

    @Modifying
    @Query("UPDATE BorrowRecord b SET b.status = :newStatus WHERE b.status = :currentStatus AND b.dueDate < :today")
    int markOverdueRecords(
            @Param("currentStatus") BorrowStatus currentStatus,
            @Param("newStatus") BorrowStatus newStatus,
            @Param("today") LocalDate today
    );
}
