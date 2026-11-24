package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.service.CurrencyService;
import com.example.currency_exchange.service.ExchangeService; // <-- Добавлен импорт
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
    private final ExchangeService exchangeService; // <-- Добавлено поле

    // <-- Обновлен конструктор
    public AdminController(CurrencyService currencyService, ExchangeService exchangeService) {
        this.currencyService = currencyService;
        this.exchangeService = exchangeService;
    }

    // 1. Список всех валют и общая сумма комиссий
    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("currencies", currencyService.getAllCurrencies());
        model.addAttribute("totalCommission", exchangeService.getTotalCommission()); // <-- Передаем сумму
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

    // 3. Удаление валюты
    @PostMapping("/delete")
    public String deleteCurrency(@RequestParam Long id, RedirectAttributes redirectAttributes) {
        try {
            currencyService.deleteCurrency(id);
            redirectAttributes.addFlashAttribute("success", "Валюта удалена.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: возможно, эта валюта используется в операциях.");
        }
        return "redirect:/admin";
    }

    // 4. Обновление курса валюты
    @PostMapping("/update")
    public String updateCurrencyRate(@RequestParam Long id,
                                     @RequestParam Double rateToBase,
                                     RedirectAttributes redirectAttributes) {
        try {
            Currency currency = currencyService.getAllCurrencies().stream()
                    .filter(c -> c.getId().equals(id)).findFirst().orElseThrow();
            currency.setRateToBase(rateToBase);
            currencyService.saveCurrency(currency);
            redirectAttributes.addFlashAttribute("success", "Курс обновлен.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении курса.");
        }
        return "redirect:/admin";
    }
}