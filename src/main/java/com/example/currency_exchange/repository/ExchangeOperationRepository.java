package com.example.currency_exchange.repository;

import com.example.currency_exchange.model.ExchangeOperation;
import com.example.currency_exchange.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExchangeOperationRepository extends JpaRepository<ExchangeOperation, Long> {
    // Для страницы "Мои операции"
    List<ExchangeOperation> findByUser(User user);
}