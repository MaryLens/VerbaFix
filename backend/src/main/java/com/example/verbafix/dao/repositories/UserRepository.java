package com.example.verbafix.dao.repositories;

import com.example.verbafix.dao.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    long countByCreatedAtAfter(LocalDateTime date);
}
