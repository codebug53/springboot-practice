package com.practice.library.controller;

import com.practice.library.dto.CreateMemberRequest;
import com.practice.library.dto.MemberResponse;
import com.practice.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse registerMember(@Valid @RequestBody CreateMemberRequest request) {
        return memberService.registerMember(request);
    }

    @GetMapping
    public List<MemberResponse> listMembers() {
        return memberService.listMembers();
    }

    @GetMapping("/{id}")
    public MemberResponse getMember(@PathVariable Long id) {
        return memberService.getMember(id);
    }
}
