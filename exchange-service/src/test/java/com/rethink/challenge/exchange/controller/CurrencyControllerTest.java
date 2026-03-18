package com.rethink.challenge.exchange.controller;

import com.rethink.challenge.exchange.dto.model.CurrencyDTO;
import com.rethink.challenge.exchange.dto.request.ConversionRequest;
import com.rethink.challenge.exchange.dto.request.CurrencyCreateRequest;
import com.rethink.challenge.exchange.dto.response.ConversionResponse;
import com.rethink.challenge.exchange.service.CurrencyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

class CurrencyControllerTest {

    @Mock
    private CurrencyService service;

    @InjectMocks
    private CurrencyController controller;

    @BeforeEach
    void setUp() {
        openMocks(this);
    }

    @Test
    void shouldCreateCurrency() {
        CurrencyCreateRequest request = CurrencyCreateRequest.builder()
                .label("Euro")
                .value(6.0)
                .tax(0.03)
                .build();

        CurrencyDTO expected = CurrencyDTO.builder()
                .id(1)
                .label("Euro")
                .value(6.0)
                .tax(0.03)
                .build();

        when(service.create(any(CurrencyCreateRequest.class))).thenReturn(expected);

        ResponseEntity<CurrencyDTO> response = controller.create(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Euro", Objects.requireNonNull(response.getBody()).getLabel());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldFindAllCurrencies() {
        CurrencyDTO currency = CurrencyDTO.builder()
                .id(1)
                .label("USD")
                .value(5.0)
                .tax(0.02)
                .build();

        Page<CurrencyDTO> page = new PageImpl<>(List.of(currency));

        when(service.findAll(any(Pageable.class))).thenReturn(page);

        ResponseEntity<Page<CurrencyDTO>> response = controller.findAll(Pageable.unpaged());

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, Objects.requireNonNull(response.getBody()).getTotalElements());
        verify(service, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void shouldFindCurrencyByLabel() {
        CurrencyDTO expected = CurrencyDTO.builder()
                .id(1)
                .label("USD")
                .value(5.0)
                .tax(0.02)
                .build();

        when(service.findByLabel("USD")).thenReturn(expected);

        ResponseEntity<CurrencyDTO> response = controller.findByLabel("USD");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("USD", Objects.requireNonNull(response.getBody()).getLabel());
        verify(service, times(1)).findByLabel("USD");
    }

    @Test
    void shouldUpdateCurrency() {
        CurrencyDTO dto = CurrencyDTO.builder()
                .id(1)
                .label("USD")
                .value(5.5)
                .tax(0.025)
                .build();

        when(service.update(any(CurrencyDTO.class))).thenReturn(dto);

        ResponseEntity<CurrencyDTO> response = controller.update(dto);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(5.5, Objects.requireNonNull(response.getBody()).getValue());
        verify(service, times(1)).update(dto);
    }

    @Test
    void shouldDeleteCurrency() {
        Integer id = 1;

        doNothing().when(service).delete(id);

        ResponseEntity<Void> response = controller.delete(id);

        assertEquals(204, response.getStatusCode().value());
        verify(service, times(1)).delete(id);
    }

    @Test
    void shouldConvertCurrency() {
        ConversionRequest request = new ConversionRequest();
        request.setPrice(100.0);

        ConversionResponse expected = new ConversionResponse();
        expected.setConvertedPrice(480.0);
        expected.setTargetCurrency("BRL");

        when(service.convert(request, "BRL")).thenReturn(expected);

        ResponseEntity<ConversionResponse> response = controller.convert(request, "BRL");

        assertEquals(200, response.getStatusCode().value());
        assertEquals(480.0, Objects.requireNonNull(response.getBody()).getConvertedPrice());
        assertEquals("BRL", response.getBody().getTargetCurrency());
        verify(service, times(1)).convert(request, "BRL");
    }

}
