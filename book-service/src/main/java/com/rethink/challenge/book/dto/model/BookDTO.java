package com.rethink.challenge.book.dto.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDTO {

    private Integer id;

    @NotBlank(message = "name is required")
    private String name;

    @NotNull(message = "price is required")
    private Double price;
}

