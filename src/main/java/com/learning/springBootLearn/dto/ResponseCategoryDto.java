package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.CategoryType;
import lombok.Getter;

public class ResponseCategoryDto extends CreateCategoryDto{
    @Getter
    private int id;

    public ResponseCategoryDto(String name, CategoryType type, int id) {
        super(name, type);
        this.id = id;
    }

}
