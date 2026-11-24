package com.example.currency_exchange.controller;

import com.example.currency_exchange.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Показывает страницу логина
    @GetMapping("/login")
    public String login() {
        return "login"; // Ищет login.html в папке templates
    }

    // Показывает страницу регистрации
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register"; // Ищет register.html в папке templates
    }

    // Обрабатывает форму регистрации
    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               Model model) {
        try {
            userService.registerNewUser(username, password);
            return "redirect:/login?registered"; // Успех - идем на страницу входа
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register"; // Ошибка - возвращаемся на форму
        }
    }
}