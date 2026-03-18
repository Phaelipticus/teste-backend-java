package com.rethink.challenge.book.config;

import feign.codec.ErrorDecoder;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.annotation.Bean;

public class FeignConfig {
    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> switch (response.status()) {
            case 404 -> new EntityNotFoundException("Currency not found");
            case 409 -> new IllegalArgumentException("Currency conflict");
            default -> new RuntimeException("Exchange call failed: HTTP " + response.status());
        };
    }
}
