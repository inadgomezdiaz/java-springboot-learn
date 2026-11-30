package com.learning.springBootLearn.controllers;

import com.learning.springBootLearn.dto.ResponseCategoryDto;
import com.learning.springBootLearn.dto.CreateCategoryDto;
import com.learning.springBootLearn.dto.UpdateCategoryDto;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.services.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/global")
    public ResponseEntity<ResponseCategoryDto> createGlobalCategory(@RequestBody CreateCategoryDto categoryRequestDto) {
        ResponseCategoryDto createdCategory = categoryService.createGlobalCategory(categoryRequestDto);
        return ResponseEntity.status(201).body(createdCategory);
    }

    @PostMapping("/custom")
    public ResponseEntity<ResponseCategoryDto> createCustomCategory(@RequestBody CreateCategoryDto categoryRequestDto, @AuthenticationPrincipal User user) {
        ResponseCategoryDto createdCategory = categoryService.createCustomCategory(categoryRequestDto, user);
        return ResponseEntity.status(201).body(createdCategory);
    }

    @GetMapping()
    public ResponseEntity<List<ResponseCategoryDto>> getCategories(@AuthenticationPrincipal User user) {
        List<ResponseCategoryDto> categories = categoryService.getCategories(user.getId());
        return ResponseEntity.ok(categories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseCategoryDto> updateCategory(@PathVariable int id, @RequestBody UpdateCategoryDto categoryRequestDto) {
        ResponseCategoryDto updatedCategory = categoryService.updateCategory(id, categoryRequestDto);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}