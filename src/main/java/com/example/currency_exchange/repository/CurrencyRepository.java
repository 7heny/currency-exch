package com.example.currency_exchange.repository;

import com.example.currency_exchange.model.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    // Spring сам поймет этот метод по его названию
    Optional<Currency> findByCode(String code);
}