package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Setter;

import java.time.LocalDate;

public class TransactionResponseDto {
    int id;

    @NotNull
    @Setter
    double amount;

    @NotNull
    @Setter
    LocalDate date;

    @NotNull
    @Setter
    TransactionType type;

    @NotNull
    @Setter
    String description;

    @NotNull
    @Setter
    String category;

    public TransactionResponseDto(int id, double amount, LocalDate date, TransactionType type, String description, String category) {
        this.id = id;
        this.amount = amount;
        this.date = date;
        this.type = type;
        this.description = description;
        this.category = category;
    }
}
