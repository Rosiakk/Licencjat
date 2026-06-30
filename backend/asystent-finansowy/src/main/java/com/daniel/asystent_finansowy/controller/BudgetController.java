package com.daniel.asystent_finansowy.controller;


import com.daniel.asystent_finansowy.dto.BudgetDto;
import com.daniel.asystent_finansowy.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;


@CrossOrigin
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public ResponseEntity<List<BudgetDto>> getBudgets(Principal principal) {
        List<BudgetDto> userBudgets = budgetService.getAllUserBudgets(principal.getName());

        return ResponseEntity.ok(userBudgets);
    }

    @PostMapping
    public ResponseEntity<BudgetDto> addBudget(@RequestBody BudgetDto budgetDto, Principal principal) {
        BudgetDto savedBudget = budgetService.createNewBudget(budgetDto, principal.getName());
        return ResponseEntity.ok(savedBudget);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBudget(@PathVariable Long id, Principal principal) {
        budgetService.deleteBudget(id, principal.getName());
        return ResponseEntity.ok("Budżet został pomyślnie usunięty");
    }


    @PutMapping("/{id}")
    public ResponseEntity<BudgetDto> updateBudget (@PathVariable Long id, @RequestBody BudgetDto budgetDto, Principal principal) {

        BudgetDto updatedBudget = budgetService.updateBudget(id, budgetDto, principal.getName());

        return ResponseEntity.ok(updatedBudget);
    }


}





