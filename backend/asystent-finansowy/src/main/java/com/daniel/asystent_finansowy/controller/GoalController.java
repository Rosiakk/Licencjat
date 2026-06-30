package com.daniel.asystent_finansowy.controller;

import com.daniel.asystent_finansowy.dto.GoalRequest;
import com.daniel.asystent_finansowy.dto.GoalDto;
import com.daniel.asystent_finansowy.service.GoalService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@CrossOrigin("*")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public ResponseEntity<List<GoalDto>> getGoals(Authentication authentication) {
        return ResponseEntity.ok(goalService.getUsersGoals(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<GoalDto> createGoal(@RequestBody GoalDto goalDto, Authentication authentication) {
        return ResponseEntity.ok(goalService.createGoal(goalDto, authentication.getName()));
    }

    @PostMapping("/{id}/add-funds")
    public ResponseEntity<GoalDto> addFunds(@PathVariable Long id, @RequestBody GoalRequest request, Authentication authentication) {
        return ResponseEntity.ok(goalService.addFundsToGoal(id, request.getBudgetId(), request.getAmount(), authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id, Authentication authentication) {
        goalService.deleteGoal(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}