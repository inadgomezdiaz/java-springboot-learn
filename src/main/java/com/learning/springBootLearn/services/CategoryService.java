package com.learning.springBootLearn.services;

import com.learning.springBootLearn.Mappers.CategoryMapper;
import com.learning.springBootLearn.dto.CreateCategoryDto;
import com.learning.springBootLearn.dto.ResponseCategoryDto;
import com.learning.springBootLearn.dto.UpdateCategoryDto;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.exceptions.ResourceNotFoundException;
import com.learning.springBootLearn.repositories.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public ResponseCategoryDto createCustomCategory(CreateCategoryDto dto, User user) {
        Category category = categoryMapper.fromDtoToEntity(dto.getName(), dto.getType(), user);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.fromEntityToResponseDto(savedCategory);
    }
    public ResponseCategoryDto createGlobalCategory(CreateCategoryDto dto) {
        Category category = categoryMapper.fromDtoToEntity(dto.getName(), dto.getType(), null);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.fromEntityToResponseDto(savedCategory);
    }
    public List<ResponseCategoryDto> getCategories(int userId) {

        return categoryRepository.findAvailableCategories(userId).stream()
                .map(categoryMapper::fromEntityToResponseDto)
                .collect(java.util.stream.Collectors.toList());

    }

    public Category updateCategory(int categoryId, UpdateCategoryDto dto) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if (dto.getName() != null) {
            category.setName(dto.getName());
        }
        if (dto.getType() != null) {
            category.setType(dto.getType());
        }
        return categoryRepository.save(category);
    }

    public Category getCategoryById(int categoryId) {
        return categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}
