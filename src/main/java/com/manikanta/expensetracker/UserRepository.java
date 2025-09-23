package com.manikanta.expensetracker;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // Spring Data JPA automatically creates the query to find a user by their email
    Optional<User> findByEmail(String email);
}