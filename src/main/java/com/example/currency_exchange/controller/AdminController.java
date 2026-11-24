package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.service.CurrencyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CurrencyService currencyService;

    public AdminController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    // 1. Список всех валют
    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("currencies", currencyService.getAllCurrencies());
        return "admin";
    }

    // 2. Добавляет новую валюту
    @PostMapping("/add")
    public String addCurrency(@RequestParam String code,
                              @RequestParam String name,
                              @RequestParam Double rateToBase,
                              RedirectAttributes redirectAttributes) {
        try {
            String formattedCode = code.toUpperCase();
            currencyService.saveCurrency(new Currency(formattedCode, name, rateToBase));
            redirectAttributes.addFlashAttribute("success", "Валюта успешно добавлена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении: возможно, такая валюта уже существует.");
        }
        return "redirect:/admin";
    }
}