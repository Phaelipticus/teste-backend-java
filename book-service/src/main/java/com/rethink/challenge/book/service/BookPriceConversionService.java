package com.rethink.challenge.book.service;

import com.rethink.challenge.book.dto.model.BookDTO;
import com.rethink.challenge.book.dto.request.ConversionRequest;
import com.rethink.challenge.book.dto.response.BookPriceDetailsDTO;
import com.rethink.challenge.book.dto.response.ConversionResponse;
import com.rethink.challenge.book.service.client.ExchangeClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class BookPriceConversionService {

    private final ExchangeClient exchangeClient;

    public BookPriceDetailsDTO convertBook(BookDTO book, String targetCurrency) {
        ConversionResponse conv = exchangeClient.convertUSD(
                targetCurrency,
                ConversionRequest.builder().price(book.getPrice()).build()
        );

        return BookPriceDetailsDTO.builder()
                .id(book.getId())
                .name(book.getName())
                .priceUSD(book.getPrice())
                .convertedPrice(conv.getConvertedPrice())
                .targetCurrency(conv.getTargetCurrency())
                .build();
    }
}

