package com.rethink.challenge.exchange.controller;

import com.rethink.challenge.exchange.dto.model.CurrencyDTO;
import com.rethink.challenge.exchange.dto.request.ConversionRequest;
import com.rethink.challenge.exchange.dto.request.CurrencyCreateRequest;
import com.rethink.challenge.exchange.dto.response.ConversionResponse;
import com.rethink.challenge.exchange.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exchange-service")
@RequiredArgsConstructor
public class CurrencyController {

    private final CurrencyService service;

    @PostMapping("/new-currency")
    public ResponseEntity<CurrencyDTO> create(@RequestBody CurrencyCreateRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/find-all")
    public ResponseEntity<Page<CurrencyDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/find-by-currency-label/{label}")
    public ResponseEntity<CurrencyDTO> findByLabel(@PathVariable String label) {
        return ResponseEntity.ok(service.findByLabel(label));
    }

    @PutMapping("/update")
    public ResponseEntity<CurrencyDTO> update(@RequestBody CurrencyDTO dto) {
        return ResponseEntity.ok(service.update(dto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/convert/USD/{toCurrency}")
    public ResponseEntity<ConversionResponse> convert(@RequestBody ConversionRequest request,
                                                      @PathVariable String toCurrency) {
        return ResponseEntity.ok(service.convert(request, toCurrency));
    }
}

