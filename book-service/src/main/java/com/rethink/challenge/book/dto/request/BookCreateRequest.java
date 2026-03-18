package com.rethink.challenge.book.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookCreateRequest {

    @Schema(example = "Java For Masters")
    @NotBlank(message = "name is required")
    private String name;

    @Schema(example = "97.48", description = "Book price in USD")
    @NotNull(message = "price is required")
    @Positive(message = "price must be > 0")
    private Double price;
}
