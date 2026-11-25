package com.example.currency_exchange.service;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.model.ExchangeOperation;
import com.example.currency_exchange.model.User;
import com.example.currency_exchange.repository.ExchangeOperationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExchangeService {

    private final ExchangeOperationRepository operationRepository;

    public ExchangeService(ExchangeOperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    // Логика обмена: считаем курс и комиссию 1%
    public ExchangeOperation exchange(User user, Currency from, Currency to, Double amount, boolean isTest) {
        // 1. Считаем сумму в базовой валюте (например, в рублях)
        double amountInBase = amount * from.getRateToBase();

        // 2. Считаем комиссию (1%)
        double commissionInBase = amountInBase * 0.01;

        // 3. Вычитаем комиссию
        double amountAfterCommission = amountInBase - commissionInBase;

        // 4. Переводим в целевую валюту
        double resultAmount = amountAfterCommission / to.getRateToBase();

        // 5. Создаем и сохраняем запись об операции
        ExchangeOperation operation = new ExchangeOperation();
        operation.setUser(user);
        operation.setFromCurrency(from);
        operation.setToCurrency(to);
        operation.setAmount(amount);
        operation.setResultAmount(resultAmount);
        operation.setCommission(commissionInBase); // Сохраняем комиссию в базовой валюте
        operation.setTimestamp(LocalDateTime.now());
        operation.setTest(isTest);

        return operationRepository.save(operation);
    }
    // Получить историю операций конкретного пользователя
    public List<ExchangeOperation> getUserOperations(User user) {
        return operationRepository.findByUser(user);
    }
    // Считаем общую сумму комиссий
    public double getTotalCommission() {
        return operationRepository.findAll().stream()
                .filter(op -> !op.isTest()) // <-- Игнорируем тестовые
                .mapToDouble(ExchangeOperation::getCommission)
                .sum();
    }
}