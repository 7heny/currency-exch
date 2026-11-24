package com.example.currency_exchange.controller;

import com.example.currency_exchange.model.Currency;
import com.example.currency_exchange.model.User;
import com.example.currency_exchange.repository.ExchangeOperationRepository;
import com.example.currency_exchange.repository.UserRepository;
import com.example.currency_exchange.service.CurrencyService;
import com.example.currency_exchange.service.ExchangeService;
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
    private final ExchangeService exchangeService;
    private final UserRepository userRepository;
    private final ExchangeOperationRepository operationRepository;

    public AdminController(CurrencyService currencyService,
                           ExchangeService exchangeService,
                           UserRepository userRepository,
                           ExchangeOperationRepository operationRepository) {
        this.currencyService = currencyService;
        this.exchangeService = exchangeService;
        this.userRepository = userRepository;
        this.operationRepository = operationRepository;
    }

    // 1. Главная страница админки
    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("currencies", currencyService.getAllCurrencies());
        model.addAttribute("totalCommission", exchangeService.getTotalCommission());

        // Добавляем новые данные для отображения
        model.addAttribute("operations", operationRepository.findAll()); // Все операции
        model.addAttribute("users", userRepository.findAll()); // Все пользователи
        model.addAttribute("totalOperations", operationRepository.count()); // Количество операций

        return "admin";
    }

    // 2. Добавляение новой валюты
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

    // 5. Сделать пользователя админом
    @PostMapping("/make-admin")
    public String makeAdmin(@RequestParam Long userId, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setRole("ROLE_ADMIN");
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("success", "Пользователь " + user.getUsername() + " теперь Админ!");
        return "redirect:/admin";
    }
}