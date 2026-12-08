package com.practice.library.dto;

import com.practice.library.model.WaitlistEntry;
import com.practice.library.model.WaitlistStatus;

import java.time.Instant;

public record WaitlistEntryResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberEmail,
        WaitlistStatus status,
        Instant requestedAt,
        Instant notifiedAt
) {
    public static WaitlistEntryResponse from(WaitlistEntry entry) {
        return new WaitlistEntryResponse(
                entry.getId(),
                entry.getBook().getId(),
                entry.getBook().getTitle(),
                entry.getMember().getId(),
                entry.getMember().getEmail(),
                entry.getStatus(),
                entry.getRequestedAt(),
                entry.getNotifiedAt()
        );
    }
}
