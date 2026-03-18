package com.rethink.challenge.book.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookPriceDetailsDTO {
    private Integer id;
    private String name;
    private Double priceUSD;
    private Double convertedPrice;
    private String targetCurrency;
}
