package com.rethink.challenge.exchange.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyCreateRequest {
    private String label;
    private Double value;
    private Double tax;
}

