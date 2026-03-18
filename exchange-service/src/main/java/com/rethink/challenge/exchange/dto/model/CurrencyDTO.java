package com.rethink.challenge.exchange.dto.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyDTO {
    private Integer id;
    private String label;
    private Double value;
    private Double tax;
}
