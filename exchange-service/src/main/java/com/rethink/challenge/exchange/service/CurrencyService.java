package com.rethink.challenge.exchange.service;

import com.rethink.challenge.exchange.dto.model.CurrencyDTO;
import com.rethink.challenge.exchange.dto.request.ConversionRequest;
import com.rethink.challenge.exchange.dto.request.CurrencyCreateRequest;
import com.rethink.challenge.exchange.dto.response.ConversionResponse;
import com.rethink.challenge.exchange.entity.Currency;
import com.rethink.challenge.exchange.repository.CurrencyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final CurrencyRepository repository;

    @Transactional
    public CurrencyDTO create(CurrencyCreateRequest dto) {
        String normalized = normalize(dto.getLabel());
        if (repository.existsByLabelIgnoreCase(normalized)) {
            throw new IllegalArgumentException("Currency label already exists: " + normalized);
        }
        Currency currency = Currency.builder()
                .label(normalized)
                .value(dto.getValue())
                .tax(dto.getTax())
                .build();
        return toDTO(repository.save(currency));
    }

    @Transactional
    public CurrencyDTO update(CurrencyDTO dto) {
        Currency entity = repository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Currency not found"));

        String newLabel = normalize(dto.getLabel());
        if (!entity.getLabel().equalsIgnoreCase(newLabel) &&
                repository.existsByLabelIgnoreCase(newLabel)) {
            throw new IllegalArgumentException("Currency label already exists: " + newLabel);
        }

        entity.setLabel(newLabel);
        entity.setValue(dto.getValue());
        entity.setTax(dto.getTax());
        return toDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Currency not found");
        }
        repository.deleteById(id);
    }

    public Page<CurrencyDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toDTO);
    }

    public CurrencyDTO findByLabel(String label) {
        return repository.findByLabelIgnoreCase(normalize(label))
                .map(this::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("Currency not found"));
    }

    public ConversionResponse convert(ConversionRequest request, String toCurrency) {
        if (request == null || request.getPrice() == null) {
            throw new IllegalArgumentException("Price is required");
        }
        if (request.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be non-negative");
        }

        Currency currency = repository.findByLabelIgnoreCase(normalize(toCurrency))
                .orElseThrow(() -> new EntityNotFoundException("Currency not found"));

        BigDecimal price = bd(request.getPrice());
        BigDecimal value = bd(currency.getValue());
        BigDecimal tax   = bd(currency.getTax());

        BigDecimal factor = BigDecimal.ONE.add(tax);
        BigDecimal converted = price.multiply(value).multiply(factor)
                .setScale(2, RoundingMode.HALF_UP);

        return ConversionResponse.builder()
                .convertedPrice(converted.doubleValue())
                .targetCurrency(currency.getLabel())
                .build();
    }

    // ---------- helpers ----------
    private static String normalize(String label) {
        return label == null ? null : label.trim().toUpperCase(Locale.ROOT);
    }

    private static BigDecimal bd(Double d) {
        return BigDecimal.valueOf(d);
    }

    private CurrencyDTO toDTO(Currency c) {
        return CurrencyDTO.builder()
                .id(c.getId())
                .label(c.getLabel())
                .value(c.getValue())
                .tax(c.getTax())
                .build();
    }
}
