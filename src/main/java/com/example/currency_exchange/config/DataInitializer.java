package com.example.currency_exchange.config;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.model.User;
import com.example.currency_exchange.repository.CurrencyRepository;
import com.example.currency_exchange.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository,
                                      CurrencyRepository currencyRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            // Админ
            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(new User("admin", passwordEncoder.encode("admin123"), "ROLE_ADMIN"));
            }

            // Добавляем валюты, если база пуста
            if (currencyRepository.count() == 0) {
                currencyRepository.save(new Currency("RUB", "Российский рубль", 1.0)); // Базовая
                currencyRepository.save(new Currency("USD", "Доллар США", 90.0));
                currencyRepository.save(new Currency("EUR", "Евро", 100.0));
            }
        };
    }
}