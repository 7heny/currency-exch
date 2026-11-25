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

        // Получаем текущего пользователя
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(username).orElseThrow();

        // Проверяем, является ли он админом
        boolean isAdmin = currentUser.getRole().equals("ROLE_ADMIN");

        Currency from = currencyService.getAllCurrencies().stream()
                .filter(c -> c.getId().equals(fromCurrencyId)).findFirst().orElseThrow();
        Currency to = currencyService.getAllCurrencies().stream()
                .filter(c -> c.getId().equals(toCurrencyId)).findFirst().orElseThrow();

        try {
            // Передаем флаг isAdmin в сервис
            exchangeService.exchange(currentUser, from, to, amount, isAdmin);

            if (isAdmin) {
                redirectAttributes.addFlashAttribute("success", "Тестовый обмен выполнен! (Не учитывается в статистике)");
            } else {
                redirectAttributes.addFlashAttribute("success", "Обмен успешно выполнен!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обмене: " + e.getMessage());
        }

        return "redirect:/exchange";
    }
}