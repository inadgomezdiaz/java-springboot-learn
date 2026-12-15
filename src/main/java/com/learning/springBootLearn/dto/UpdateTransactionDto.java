package com.learning.springBootLearn.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

public class UpdateTransactionDto {
    @Getter
    @Setter
    @Positive
    private Double amount;

    @Getter
    @Setter
    private LocalDate date;

    @Getter
    @Setter
    private String description;

    @Getter
    @Setter
    @Positive
    private Integer categoryId;
}
