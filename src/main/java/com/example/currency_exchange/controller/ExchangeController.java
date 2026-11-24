package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.model.User;
import com.example.currency_exchange.repository.UserRepository;
import com.example.currency_exchange.service.CurrencyService;
import com.example.currency_exchange.service.ExchangeService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ExchangeController {

    private final CurrencyService currencyService;
    private final ExchangeService exchangeService;
    private final UserRepository userRepository;

    public ExchangeController(CurrencyService currencyService,
                              ExchangeService exchangeService,
                              UserRepository userRepository) {
        this.currencyService = currencyService;
        this.exchangeService = exchangeService;
        this.userRepository = userRepository;
    }

    // Показывает страницу обмена
    @GetMapping("/exchange")
    public String showExchangePage(Model model) {
        List<Currency> currencies = currencyService.getAllCurrencies();
        model.addAttribute("currencies", currencies);
        return "exchange";
    }

    // Обрабатывает кнопку "Обменять"
    @PostMapping("/exchange")
    public String performExchange(@RequestParam Long fromCurrencyId,
                                  @RequestParam Long toCurrencyId,
                                  @RequestParam Double amount,
                                  RedirectAttributes redirectAttributes) {

        // 1. Получаем текущего залогиненного пользователя
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow();

        // 2. Находим валюты в базе
        Currency from = currencyService.getAllCurrencies().stream()
                .filter(c -> c.getId().equals(fromCurrencyId)).findFirst().orElseThrow();
        Currency to = currencyService.getAllCurrencies().stream()
                .filter(c -> c.getId().equals(toCurrencyId)).findFirst().orElseThrow();

        // 3. Выполняем обмен через сервис
        try {
            exchangeService.exchange(currentUser, from, to, amount);
            redirectAttributes.addFlashAttribute("success", "Обмен успешно выполнен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обмене: " + e.getMessage());
        }

        return "redirect:/exchange"; // Возвращаемся на ту же страницу
    }
}