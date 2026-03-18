package com.rethink.challenge.exchange.repository;

import com.rethink.challenge.exchange.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface CurrencyRepository extends JpaRepository<Currency, Integer> {

    Optional<Currency> findByLabelIgnoreCase(String label);

    boolean existsByLabelIgnoreCase(String label);
}
