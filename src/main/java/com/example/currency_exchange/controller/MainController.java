package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.service.CurrencyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class MainController {

    private final CurrencyService currencyService;

    public MainController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Получаем все валюты из базы
        List<Currency> currencies = currencyService.getAllCurrencies();
        // Передаем их в HTML
        model.addAttribute("currencies", currencies);
        return "index"; // Ищем файл index.html в папке templates
    }
}