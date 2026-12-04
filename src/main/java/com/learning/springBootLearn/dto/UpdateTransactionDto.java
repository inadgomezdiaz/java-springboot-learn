package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.TransactionType;
import lombok.Getter;

import java.time.LocalDate;

public class UpdateTransactionDto {
    @Getter
    double amount;

    @Getter
    LocalDate date;

    @Getter
    TransactionType type;

    @Getter
    String description;

    @Getter
    int categoryId;
}
