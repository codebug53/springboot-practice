package com.practice.library.controller;

import com.practice.library.dto.BookResponse;
import com.practice.library.dto.CreateBookRequest;
import com.practice.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addBook(@Valid @RequestBody CreateBookRequest request) {
        return bookService.addBook(request);
    }

    @GetMapping
    public List<BookResponse> listBooks(@RequestParam(required = false) String query) {
        return bookService.listBooks(query);
    }

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return bookService.getBook(id);
    }
}
