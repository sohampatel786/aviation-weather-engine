package com.weatherrisk.repository;

import com.weatherrisk.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for User entity.
 * Provides CRUD operations plus custom finder methods for authentication.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by exact username match.
     * Used during login/authentication.
     */
    Optional<User> findByUsername(String username);

    /**
     * Checks if a username already exists.
     * Used during registration to prevent duplicates.
     */
    boolean existsByUsername(String username);
}