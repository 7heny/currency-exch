package com.example.currency_exchange.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;       // Например: USD, EUR, RUB
    private String name;       // Например: Доллар США
    private Double rateToBase; // Курс к базовой валюте (например, к рублю)

    // Пустой конструктор обязателен для JPA (Hibernate)
    public Currency() {
    }

    public Currency(String code, String name, Double rateToBase) {
        this.code = code;
        this.name = name;
        this.rateToBase = rateToBase;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getRateToBase() {
        return rateToBase;
    }

    public void setRateToBase(Double rateToBase) {
        this.rateToBase = rateToBase;
    }
}