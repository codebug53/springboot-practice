package com.practice.library.service;

import com.practice.library.dto.BookResponse;
import com.practice.library.dto.CreateBookRequest;
import com.practice.library.exception.BusinessRuleException;
import com.practice.library.exception.ResourceNotFoundException;
import com.practice.library.model.Book;
import com.practice.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public BookResponse addBook(CreateBookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessRuleException("Book already exists with ISBN: " + request.getIsbn());
        }
        Book book = new Book(
                request.getIsbn(),
                request.getTitle(),
                request.getAuthor(),
                request.getTotalCopies()
        );
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public BookResponse getBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return BookResponse.from(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> listBooks(String query) {
        List<Book> books = (query == null || query.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
        return books.stream().map(BookResponse::from).toList();
    }
}
