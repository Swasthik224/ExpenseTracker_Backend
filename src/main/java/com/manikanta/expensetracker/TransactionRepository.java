package com.manikanta.expensetracker;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Find all transactions belonging to a specific user, ordered by date
    List<Transaction> findByUserIdOrderByDateDesc(Long userId);
}