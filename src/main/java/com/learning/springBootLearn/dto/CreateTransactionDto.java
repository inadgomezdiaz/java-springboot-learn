package com.learning.springBootLearn.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class CreateTransactionDto {
    @NotNull
    @Positive
    @Getter
    @Setter
    private Double amount;

    @NotNull
    @Getter
    @Setter
    private LocalDate date;

    @NotNull
    @Getter
    @Setter
    private String description;

    @NotNull
    @Positive
    @Getter
    @Setter
    private Integer categoryId;

}
