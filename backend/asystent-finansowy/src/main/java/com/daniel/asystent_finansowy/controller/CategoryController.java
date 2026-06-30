package com.daniel.asystent_finansowy.controller;


import com.daniel.asystent_finansowy.dto.CategoryDto;
import com.daniel.asystent_finansowy.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;



@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;


    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @GetMapping
    public ResponseEntity<List<CategoryDto>> getCategories(Principal principal) {

        return ResponseEntity.ok(categoryService.getUsersCategories(principal.getName()));
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(Principal principal, @RequestBody CategoryDto categoryDto) {
        return ResponseEntity.ok(categoryService.createCategory(categoryDto, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(Principal principal, @PathVariable Long id) {
        categoryService.deleteCategory(id, principal.getName());
        return ResponseEntity.ok("Kategoria została pomyślnie usunięta");
    }

}
