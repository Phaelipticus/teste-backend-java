package com.rethink.challenge.book.controller;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.BookCreateRequest;
import com.rethink.challenge.book.dto.response.BookPriceDetailsDTO;
import com.rethink.challenge.book.service.BookPriceConversionService;
import com.rethink.challenge.book.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/book-service")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BookPriceConversionService conversionService;

    @PostMapping("/new-book")
    public ResponseEntity<BookDTO> create(@RequestBody @Valid BookCreateRequest request) {
        return ResponseEntity.ok(bookService.create(request));
    }

    @GetMapping("/find-all")
    public ResponseEntity<Page<BookDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(bookService.findAll(pageable));
    }

    @GetMapping("/find-by-id/{id}")
    public ResponseEntity<BookDTO> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(bookService.findById(id));
    }

    @PostMapping("/book-details/{targetCurrency}")
    public ResponseEntity<BookPriceDetailsDTO> bookDetails(@PathVariable String targetCurrency,
                                                           @RequestBody @Valid BookDTO book) {
        return ResponseEntity.ok(conversionService.convertBook(book, targetCurrency));
    }

    @PutMapping("/update")
    public ResponseEntity<BookDTO> update(@RequestBody @Valid BookDTO dto) {
        return ResponseEntity.ok(bookService.update(dto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

