package com.rethink.challenge.book.controller;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.BookCreateRequest;
import com.rethink.challenge.book.dto.response.BookPriceDetailsDTO;
import com.rethink.challenge.book.service.BookPriceConversionService;
import com.rethink.challenge.book.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @Mock
    private BookPriceConversionService conversionService;

    @InjectMocks
    private BookController controller;

    private BookDTO sampleDto;

    @BeforeEach
    void init() {
        sampleDto = BookDTO.builder()
                .id(1)
                .name("Java Fundamentals")
                .price(49.90)
                .build();
    }

    @Test
    void shouldCreateBook() {
        BookCreateRequest req = BookCreateRequest.builder()
                .name("Java For Masters")
                .price(97.48)
                .build();

        BookDTO created = BookDTO.builder()
                .id(10)
                .name(req.getName())
                .price(req.getPrice())
                .build();

        when(bookService.create(any(BookCreateRequest.class))).thenReturn(created);

        var response = controller.create(req);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().getId());
        assertEquals("Java For Masters", response.getBody().getName());
        verify(bookService).create(req);
    }

    @Test
    void shouldFindAllWithPagination() {
        Page<BookDTO> page = new PageImpl<>(
                List.of(
                        sampleDto,
                        BookDTO.builder().id(2).name("Node - The comprehensive guide").price(35.64).build()
                ),
                PageRequest.of(0, 20),
                2
        );

        when(bookService.findAll(any(Pageable.class))).thenReturn(page);

        var response = controller.findAll(Pageable.unpaged());

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getTotalElements());
        verify(bookService).findAll(any(Pageable.class));
    }

    @Test
    void shouldFindById() {
        when(bookService.findById(1)).thenReturn(sampleDto);

        var response = controller.findById(1);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Java Fundamentals", response.getBody().getName());
        verify(bookService).findById(1);
    }

    @Test
    void shouldReturnBookDetailsConverted() {
        BookPriceDetailsDTO details = BookPriceDetailsDTO.builder()
                .id(sampleDto.getId())
                .name(sampleDto.getName())
                .priceUSD(sampleDto.getPrice())
                .convertedPrice(253.27)
                .targetCurrency("BRL")
                .build();

        when(conversionService.convertBook(any(BookDTO.class), eq("BRL"))).thenReturn(details);

        var response = controller.bookDetails("BRL", sampleDto);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(253.27, response.getBody().getConvertedPrice());
        assertEquals("BRL", response.getBody().getTargetCurrency());
        verify(conversionService).convertBook(sampleDto, "BRL");
    }

    @Test
    void shouldUpdateBook() {
        BookDTO input = BookDTO.builder()
                .id(1)
                .name("Java Fundamentals 2nd Ed.")
                .price(59.90)
                .build();

        when(bookService.update(any(BookDTO.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = controller.update(input);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Java Fundamentals 2nd Ed.", response.getBody().getName());
        verify(bookService).update(input);
    }

    @Test
    void shouldDeleteBook() {
        doNothing().when(bookService).delete(1);

        var response = controller.delete(1);

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(bookService).delete(1);
    }
}
