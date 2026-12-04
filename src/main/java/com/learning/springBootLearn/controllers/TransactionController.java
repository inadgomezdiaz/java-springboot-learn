package com.learning.springBootLearn.controllers;

import com.learning.springBootLearn.dto.CreateTransactionDto;
import com.learning.springBootLearn.dto.TransactionResponseDto;
import com.learning.springBootLearn.dto.UpdateTransactionDto;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.services.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController()
@RequestMapping("/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping()
    public ResponseEntity<Page<TransactionResponseDto>> allTransaction(@PageableDefault(
            size = 10,
            sort = "date",
            direction = Sort.Direction.DESC
    ) Pageable pageable, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transactionService.getTransactionsByUser(user, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDto> getTransaction(@PathVariable int id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transactionService.getTransactionById(id, user));
    }

    @PostMapping()
    public ResponseEntity<TransactionResponseDto> createTransaction(@RequestBody CreateTransactionDto transaction, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transactionService.createTransaction(transaction, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDto> updateTransaction(@PathVariable int id, @RequestBody UpdateTransactionDto transaction, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(transactionService.updateTransaction(id, transaction, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable int id, @AuthenticationPrincipal User user) {
        transactionService.deleteTransaction(id, user);
        return ResponseEntity.noContent().build();
    }
}
