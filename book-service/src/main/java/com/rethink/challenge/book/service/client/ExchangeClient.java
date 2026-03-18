package com.rethink.challenge.book.service.client;

import com.rethink.challenge.book.config.FeignConfig;
import com.rethink.challenge.book.dto.request.ConversionRequest;
import com.rethink.challenge.book.dto.response.ConversionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "exchange-service",
        url = "${app.exchange.base-url}",
        configuration = FeignConfig.class
)
public interface ExchangeClient {

    @PostMapping("/convert/USD/{toCurrency}")
    ConversionResponse convertUSD(@PathVariable("toCurrency") String toCurrency,
                                  @RequestBody ConversionRequest request);
}
