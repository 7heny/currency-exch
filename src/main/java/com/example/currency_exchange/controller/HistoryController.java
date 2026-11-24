package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.ExchangeOperation;
import com.example.currency_exchange.model.User;
import com.example.currency_exchange.repository.UserRepository;
import com.example.currency_exchange.service.ExchangeService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HistoryController {

    private final ExchangeService exchangeService;
    private final UserRepository userRepository;

    public HistoryController(ExchangeService exchangeService, UserRepository userRepository) {
        this.exchangeService = exchangeService;
        this.userRepository = userRepository;
    }

    @GetMapping("/my-operations")
    public String showHistory(Model model) {
        // Получаем текущего пользователя
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow();

        // Получаем его операции
        List<ExchangeOperation> operations = exchangeService.getUserOperations(currentUser);

        // Передаем в HTML
        model.addAttribute("operations", operations);
        return "my-operations";
    }
}