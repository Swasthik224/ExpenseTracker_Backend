package com.manikanta.expensetracker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository; // To find the user

    // GET all transactions for the logged-in user
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByDateDesc(user.getId());
        return ResponseEntity.ok(transactions);
    }

    // ADD a new transaction for the logged-in user
    @PostMapping
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction transaction, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        transaction.setUser(user);
        Transaction savedTransaction = transactionRepository.save(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
    }

    // DELETE a transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        
        return transactionRepository.findById(id)
            .map(transaction -> {
                // IMPORTANT: Verify that the transaction belongs to the logged-in user
                if (!transaction.getUser().getId().equals(user.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // 403 Forbidden
                }
                transactionRepository.delete(transaction);
                return ResponseEntity.ok().build(); // 200 OK
            }).orElse(ResponseEntity.notFound().build()); // 404 Not Found
    }
}