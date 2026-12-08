package com.practice.library.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, updatable = false)
    private Instant joinedAt;

    protected Member() {
    }

    public Member(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
        this.joinedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }
}
