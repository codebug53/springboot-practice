package com.practice.library.dto;

import com.practice.library.model.Member;

import java.time.Instant;

public record MemberResponse(
        Long id,
        String fullName,
        String email,
        Instant joinedAt
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFullName(),
                member.getEmail(),
                member.getJoinedAt()
        );
    }
}
