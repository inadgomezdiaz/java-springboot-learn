package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.CategoryType;
import lombok.Getter;
import lombok.Setter;

public class CreateCategoryDto {
    @Setter
    @Getter
    private String name;
    @Setter
    @Getter
    private CategoryType type;

    public CreateCategoryDto(String name, CategoryType type) {
        this.name = name;
        this.type = type;
    }

}
