package com.learning.springBootLearn.Mappers;

import com.learning.springBootLearn.dto.ResponseCategoryDto;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.enums.CategoryType;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public Category fromDtoToEntity(String name, CategoryType type, User user) {
        Category category = new Category();
        category.setName(name);
        category.setType(type);
        category.setUser(user);
        return category;
    }
    public ResponseCategoryDto fromEntityToResponseDto(Category category) {
        return new ResponseCategoryDto(category.getName(), category.getType(), category.getId());
    }
}