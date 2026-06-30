package com.daniel.asystent_finansowy.controller;


import com.daniel.asystent_finansowy.dto.TransactionDto;
import com.daniel.asystent_finansowy.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@CrossOrigin
@RequestMapping("/api/transactions")
@RestController
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/budget/{budgetId}")
    public ResponseEntity<List<TransactionDto>> getTransactions(@PathVariable Long budgetId) {

        return ResponseEntity.ok(transactionService.getTransactionsByBudget(budgetId));
    }

    @PostMapping
    public ResponseEntity<TransactionDto> addTransaction(@RequestBody TransactionDto transactionDto, Principal principal) {

        return ResponseEntity.ok(transactionService.addTransaction(transactionDto, principal.getName()));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(@PathVariable Long id, Principal principal) {
        transactionService.deleteTransaction(id, principal.getName());
        return ResponseEntity.ok("Usunięto transakcję");
    }



}
