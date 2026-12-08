package com.practice.library.service;

import com.practice.library.dto.CreateMemberRequest;
import com.practice.library.dto.MemberResponse;
import com.practice.library.exception.BusinessRuleException;
import com.practice.library.exception.ResourceNotFoundException;
import com.practice.library.model.Member;
import com.practice.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public MemberResponse registerMember(CreateMemberRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Member already registered with email: " + request.getEmail());
        }
        Member member = new Member(request.getFullName(), request.getEmail());
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers() {
        return memberRepository.findAll().stream()
                .map(MemberResponse::from)
                .toList();
    }
}
