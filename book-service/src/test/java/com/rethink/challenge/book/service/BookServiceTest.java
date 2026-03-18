package com.rethink.challenge.book.service;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.BookCreateRequest;
import com.rethink.challenge.book.entity.Book;
import com.rethink.challenge.book.exception.DuplicateResourceException;
import com.rethink.challenge.book.repository.BookRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repository;

    @InjectMocks
    private BookService service;

    private BookCreateRequest createReq;
    private Book existing;

    @BeforeEach
    void setUp() {
        createReq = BookCreateRequest.builder()
                .name("Java Fundamentals")
                .price(49.90)
                .build();

        existing = Book.builder()
                .id(1)
                .name("Java Fundamentals")
                .price(49.90)
                .build();
    }

    @Test
    void create_shouldPersistAndReturnDTO_whenValidAndUnique() {
        when(repository.existsByNameIgnoreCase("Java Fundamentals")).thenReturn(false);
        when(repository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            return Book.builder().id(10).name(b.getName()).price(b.getPrice()).build();
        });

        BookDTO dto = service.create(createReq);

        assertNotNull(dto);
        assertEquals(10, dto.getId());
        assertEquals("Java Fundamentals", dto.getName());
        assertEquals(49.90, dto.getPrice());
        verify(repository).existsByNameIgnoreCase("Java Fundamentals");
        verify(repository).save(any(Book.class));
    }

    @Test
    void create_shouldThrowIllegalArgument_whenPriceInvalid() {
        BookCreateRequest bad = BookCreateRequest.builder()
                .name("X")
                .price(0.0)
                .build();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.create(bad));
        assertEquals("price must be > 0", ex.getMessage());
        verify(repository, never()).existsByNameIgnoreCase(anyString());
        verify(repository, never()).save(any());
    }

    @Test
    void create_shouldThrowDuplicateResource_whenNameAlreadyExists() {
        when(repository.existsByNameIgnoreCase("Java Fundamentals")).thenReturn(true);

        DuplicateResourceException ex = assertThrows(DuplicateResourceException.class, () -> service.create(createReq));
        assertTrue(ex.getMessage().contains("Book name already exists"));
        verify(repository, never()).save(any());
    }

    @Test
    void update_shouldPersistAndReturnDTO_whenValidAndUnique() {
        BookDTO input = BookDTO.builder()
                .id(1)
                .name("Java Fundamentals 2nd Ed.")
                .price(59.90)
                .build();

        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.existsByNameIgnoreCaseAndIdNot("Java Fundamentals 2nd Ed.", 1)).thenReturn(false);
        when(repository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookDTO updated = service.update(input);

        assertEquals(1, updated.getId());
        assertEquals("Java Fundamentals 2nd Ed.", updated.getName());
        assertEquals(59.90, updated.getPrice());
        verify(repository).findById(1);
        verify(repository).existsByNameIgnoreCaseAndIdNot("Java Fundamentals 2nd Ed.", 1);
        verify(repository).save(any(Book.class));
    }

    @Test
    void update_shouldThrowNotFound_whenIdDoesNotExist() {
        BookDTO input = BookDTO.builder().id(999).name("X").price(10.0).build();
        when(repository.findById(999)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update(input));
        verify(repository, never()).save(any());
    }

    @Test
    void update_shouldThrowIllegalArgument_whenPriceInvalid() {
        BookDTO input = BookDTO.builder().id(1).name("X").price(0.0).build();
        when(repository.findById(1)).thenReturn(Optional.of(existing));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.update(input));
        assertEquals("price must be > 0", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void update_shouldThrowDuplicateResource_whenNameAlreadyUsedByAnother() {
        BookDTO input = BookDTO.builder().id(1).name("Node - The comprehensive guide").price(35.64).build();
        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.existsByNameIgnoreCaseAndIdNot("Node - The comprehensive guide", 1)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.update(input));
        verify(repository, never()).save(any());
    }


    @Test
    void delete_shouldRemove_whenExists() {
        when(repository.existsById(5)).thenReturn(true);
        doNothing().when(repository).deleteById(5);

        service.delete(5);

        verify(repository).existsById(5);
        verify(repository).deleteById(5);
    }

    @Test
    void delete_shouldThrowNotFound_whenNotExists() {
        when(repository.existsById(5)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> service.delete(5));
        verify(repository, never()).deleteById(anyInt());
    }


    @Test
    void findById_shouldReturnDTO_whenExists() {
        when(repository.findById(1)).thenReturn(Optional.of(existing));

        BookDTO dto = service.findById(1);

        assertEquals(1, dto.getId());
        assertEquals("Java Fundamentals", dto.getName());
        assertEquals(49.90, dto.getPrice());
    }

    @Test
    void findById_shouldThrowNotFound_whenNotExists() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findById(99));
    }


    @Test
    void findAll_shouldMapToDTOPage() {
        Book b1 = existing;
        Book b2 = Book.builder().id(2).name("Node - The comprehensive guide").price(35.64).build();
        Page<Book> page = new PageImpl<>(List.of(b1, b2), PageRequest.of(0, 10), 2);

        when(repository.findAll(any(Pageable.class))).thenReturn(page);

        Page<BookDTO> res = service.findAll(Pageable.unpaged());

        assertEquals(2, res.getTotalElements());
        assertEquals("Java Fundamentals", res.getContent().get(0).getName());
        assertEquals("Node - The comprehensive guide", res.getContent().get(1).getName());
        verify(repository).findAll(any(Pageable.class));
    }
}
