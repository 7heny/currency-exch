package com.example.currency_exchange.repository;

import com.example.currency_exchange.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Нужен для Spring Security (поиск пользователя по логину)
    Optional<User> findByUsername(String username);
}