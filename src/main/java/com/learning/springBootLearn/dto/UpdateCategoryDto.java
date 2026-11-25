package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.CategoryType;
import lombok.Getter;
import lombok.Setter;

public class UpdateCategoryDto {
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private CategoryType type;
}