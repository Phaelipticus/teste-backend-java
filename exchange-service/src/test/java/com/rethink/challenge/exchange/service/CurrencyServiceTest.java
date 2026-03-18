package com.rethink.challenge.exchange.service;

import com.rethink.challenge.exchange.dto.model.CurrencyDTO;
import com.rethink.challenge.exchange.dto.request.ConversionRequest;
import com.rethink.challenge.exchange.dto.request.CurrencyCreateRequest;
import com.rethink.challenge.exchange.dto.response.ConversionResponse;
import com.rethink.challenge.exchange.entity.Currency;
import com.rethink.challenge.exchange.repository.CurrencyRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurrencyServiceTest {

    private CurrencyRepository repository;
    private CurrencyService service;

    @BeforeEach
    void setUp() {
        repository = mock(CurrencyRepository.class);
        service = new CurrencyService(repository);
    }

    @Test
    void shouldCreateCurrency() {
        CurrencyCreateRequest request = CurrencyCreateRequest.builder()
                .label("USD")
                .value(5.0)
                .tax(0.1)
                .build();

        Currency saved = Currency.builder()
                .id(1)
                .label("USD")
                .value(5.0)
                .tax(0.1)
                .build();

        when(repository.save(any())).thenReturn(saved);

        CurrencyDTO result = service.create(request);

        assertEquals("USD", result.getLabel());
        assertEquals(5.0, result.getValue());
        assertEquals(0.1, result.getTax());
        verify(repository).save(any(Currency.class));
    }

    @Test
    void shouldUpdateCurrency() {
        CurrencyDTO dto = CurrencyDTO.builder()
                .id(1)
                .label("USD")
                .value(5.5)
                .tax(0.05)
                .build();

        Currency existing = Currency.builder()
                .id(1)
                .label("USD")
                .value(5.0)
                .tax(0.1)
                .build();

        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CurrencyDTO updated = service.update(dto);

        assertEquals(5.5, updated.getValue());
        assertEquals(0.05, updated.getTax());
        verify(repository).save(any(Currency.class));
    }

    @Test
    void shouldThrowExceptionWhenCurrencyNotFoundOnUpdate() {
        CurrencyDTO dto = CurrencyDTO.builder().id(99).label("ABC").build();
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.update(dto));
    }

    @Test
    void shouldDeleteCurrency_whenExists() {
        when(repository.existsById(1)).thenReturn(true);
        doNothing().when(repository).deleteById(1);

        service.delete(1);

        verify(repository).existsById(1);
        verify(repository).deleteById(1);
    }

    @Test
    void shouldThrowNotFound_whenDeleteInexistent() {
        when(repository.existsById(999)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> service.delete(999));

        verify(repository).existsById(999);
        verify(repository, never()).deleteById(any());
    }


    @Test
    void shouldFindAllCurrencies() {
        Currency c1 = Currency.builder().id(1).label("USD").value(5.0).tax(0.1).build();
        Currency c2 = Currency.builder().id(2).label("EUR").value(6.0).tax(0.05).build();
        Page<Currency> page = new PageImpl<>(List.of(c1, c2));

        when(repository.findAll(any(Pageable.class))).thenReturn(page);

        Page<CurrencyDTO> result = service.findAll(Pageable.unpaged());

        assertEquals(2, result.getTotalElements());
        assertEquals("USD", result.getContent().get(0).getLabel());
    }

    @Test
    void shouldFindByLabel() {
        Currency currency = Currency.builder().id(1).label("USD").value(5.0).tax(0.1).build();
        when(repository.findByLabelIgnoreCase("USD")).thenReturn(Optional.of(currency));

        CurrencyDTO dto = service.findByLabel("USD");

        assertEquals("USD", dto.getLabel());
        assertEquals(5.0, dto.getValue());
    }

    @Test
    void shouldThrowExceptionWhenLabelNotFound() {
        when(repository.findByLabelIgnoreCase("XYZ")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.findByLabel("XYZ"));
    }

    @Test
    void shouldConvertCurrencyCorrectly() {
        ConversionRequest request = new ConversionRequest();
        request.setPrice(100.0);

        Currency currency = Currency.builder()
                .id(1)
                .label("EUR")
                .value(5.0)
                .tax(0.1)
                .build();

        when(repository.findByLabelIgnoreCase("EUR")).thenReturn(Optional.of(currency));

        ConversionResponse result = service.convert(request, "EUR");

        assertEquals(550.0, result.getConvertedPrice());
        assertEquals("EUR", result.getTargetCurrency());
    }

    @Test
    void shouldThrowExceptionWhenCurrencyNotFoundInConvert() {
        ConversionRequest request = new ConversionRequest();
        request.setPrice(100.0);

        when(repository.findByLabelIgnoreCase("ZZZ")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.convert(request, "ZZZ"));
    }
}

