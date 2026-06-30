package com.daniel.asystent_finansowy.service;

import com.daniel.asystent_finansowy.dto.CategoryDto;
import com.daniel.asystent_finansowy.entity.Category;
import com.daniel.asystent_finansowy.entity.User;
import com.daniel.asystent_finansowy.repository.CategoryRepository;
import com.daniel.asystent_finansowy.repository.TransactionRepository;
import com.daniel.asystent_finansowy.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<CategoryDto>  getUsersCategories(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        return categoryRepository.findByUserId(user.getId()).stream().map(category -> new CategoryDto(category.getId(), category.getName(),category.getColor())).collect(Collectors.toList());
    }

    public CategoryDto createCategory(CategoryDto categoryDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono uzytkownika"));

        Category category = new Category(categoryDto.getName(), categoryDto.getColor(), user);

        Category savedCategory = categoryRepository.save(category);

        return new CategoryDto(savedCategory.getId(),  savedCategory.getName(), savedCategory.getColor());
    }

    @Transactional
    public void deleteCategory(Long categoryId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono kategorii"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Brak uprawnień do modyfikacji tej kategorii.");
        }

        if ("Cele oszczędnościowe".equals(category.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nie można usunąć kategorii systemowej.");
        }

        boolean hasTransactions = transactionRepository.existsByCategoryId(categoryId);
        if (hasTransactions) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nie można usunąć kategorii, ponieważ są do niej przypisane wydatki. Przenieś transakcje lub je usuń przed skasowaniem kategorii.");
        }


        categoryRepository.delete(category);
    }


}
