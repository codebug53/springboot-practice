package com.practice.library.controller;

import com.practice.library.dto.WaitlistEntryResponse;
import com.practice.library.dto.WaitlistRequest;
import com.practice.library.service.WaitlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waitlist")
public class WaitlistController {

    private final WaitlistService waitlistService;

    public WaitlistController(WaitlistService waitlistService) {
        this.waitlistService = waitlistService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaitlistEntryResponse joinWaitlist(@Valid @RequestBody WaitlistRequest request) {
        return waitlistService.joinWaitlist(request);
    }

    @GetMapping("/book/{bookId}")
    public List<WaitlistEntryResponse> getBookWaitlist(@PathVariable Long bookId) {
        return waitlistService.getBookWaitlist(bookId);
    }
}
