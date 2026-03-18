package com.rethink.challenge.book.service;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.BookCreateRequest;
import com.rethink.challenge.book.entity.Book;
import com.rethink.challenge.book.exception.DuplicateResourceException;
import com.rethink.challenge.book.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class BookService {

    private final BookRepository repository;

    public BookDTO create(BookCreateRequest req) {
        String name = req.getName().trim();
        if (req.getPrice() == null || req.getPrice() <= 0) {
            throw new IllegalArgumentException("price must be > 0");
        }
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Book name already exists: " + name);
        }
        Book b = Book.builder().name(name).price(req.getPrice()).build();
        return toDTO(repository.save(b));
    }

    public BookDTO update(BookDTO dto) {
        Book e = repository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        String name = dto.getName().trim();
        if (dto.getPrice() == null || dto.getPrice() <= 0) {
            throw new IllegalArgumentException("price must be > 0");
        }
        if (repository.existsByNameIgnoreCaseAndIdNot(name, e.getId())) {
            throw new DuplicateResourceException("Book name already exists: " + name);
        }

        e.setName(name);
        e.setPrice(dto.getPrice());
        return toDTO(repository.save(e));
    }

    public void delete(Integer id) {
        if (!repository.existsById(id)) throw new EntityNotFoundException("Book not found");
        repository.deleteById(id);
    }

    public BookDTO findById(Integer id) {
        return repository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));
    }

    public Page<BookDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    private BookDTO toDTO(Book b) {
        return BookDTO.builder()
                .id(b.getId())
                .name(b.getName())
                .price(b.getPrice())
                .build();
    }
}
