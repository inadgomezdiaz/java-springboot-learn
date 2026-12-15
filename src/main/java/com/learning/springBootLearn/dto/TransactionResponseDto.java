package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.CategoryType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class TransactionResponseDto {
    @Getter
    int id;

    @NotNull
    @Getter
    @Setter
    double amount;

    @NotNull
    @Getter
    @Setter
    LocalDate date;

    @NotNull
    @Getter
    @Setter
    CategoryType type;

    @NotNull
    @Getter
    @Setter
    String description;

    @NotNull
    @Getter
    @Setter
    String category;

    public TransactionResponseDto(int id, double amount, LocalDate date,CategoryType type, String description, String category) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.description = description;
        this.category = category;
    }
}
