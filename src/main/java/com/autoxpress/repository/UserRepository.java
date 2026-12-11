package com.autoxpress.repository;

import com.autoxpress.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsernameAndActiveTrue(String username);
}
