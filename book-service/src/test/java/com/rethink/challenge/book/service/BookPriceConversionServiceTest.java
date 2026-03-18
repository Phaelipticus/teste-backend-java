package com.rethink.challenge.book.service;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.ConversionRequest;
import com.rethink.challenge.book.dto.response.BookPriceDetailsDTO;
import com.rethink.challenge.book.dto.response.ConversionResponse;
import com.rethink.challenge.book.service.client.ExchangeClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookPriceConversionServiceTest {

    @Mock
    private ExchangeClient exchangeClient;

    @InjectMocks
    private BookPriceConversionService service;

    private BookDTO book;

    @BeforeEach
    void setup() {
        book = BookDTO.builder()
                .id(8)
                .name("Java Fundamentals")
                .price(49.90)
                .build();
    }

    @Test
    void shouldConvertBookPriceUsingExchangeAndMapResponse() {

        when(exchangeClient.convertUSD(eq("BRL"), any(ConversionRequest.class)))
                .thenReturn(ConversionResponse.builder()
                        .convertedPrice(253.27)
                        .targetCurrency("BRL")
                        .build());

        BookPriceDetailsDTO result = service.convertBook(book, "BRL");

        assertNotNull(result);
        assertEquals(book.getId(), result.getId());
        assertEquals(book.getName(), result.getName());
        assertEquals(book.getPrice(), result.getPriceUSD());
        assertEquals(253.27, result.getConvertedPrice());
        assertEquals("BRL", result.getTargetCurrency());

        ArgumentCaptor<ConversionRequest> reqCaptor = ArgumentCaptor.forClass(ConversionRequest.class);
        verify(exchangeClient, times(1)).convertUSD(eq("BRL"), reqCaptor.capture());
        assertEquals(49.90, reqCaptor.getValue().getPrice());
    }

    @Test
    void shouldPassThroughNullIdAndNameWhenNotProvided() {
        BookDTO input = BookDTO.builder()
                .id(null)
                .name(null)
                .price(1.0)
                .build();

        when(exchangeClient.convertUSD(eq("EUR"), any(ConversionRequest.class)))
                .thenReturn(ConversionResponse.builder()
                        .convertedPrice(1.07)
                        .targetCurrency("EUR")
                        .build());

        BookPriceDetailsDTO result = service.convertBook(input, "EUR");

        assertNull(result.getId());
        assertNull(result.getName());
        assertEquals(1.0, result.getPriceUSD());
        assertEquals(1.07, result.getConvertedPrice());
        assertEquals("EUR", result.getTargetCurrency());

        ArgumentCaptor<ConversionRequest> reqCaptor = ArgumentCaptor.forClass(ConversionRequest.class);
        verify(exchangeClient).convertUSD(eq("EUR"), reqCaptor.capture());
        assertEquals(1.0, reqCaptor.getValue().getPrice());
    }
}
