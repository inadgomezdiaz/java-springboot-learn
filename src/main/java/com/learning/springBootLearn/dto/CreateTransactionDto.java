package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;

public class CreateTransactionDto {
    @NotNull
    @Getter
    double amount;

    @NotNull
    @Getter
    LocalDate date;

    @NotNull
    @Getter
    TransactionType type;

    @NotNull
    @Getter
    String description;

    @NotNull
    @Getter
    int categoryId;

}
