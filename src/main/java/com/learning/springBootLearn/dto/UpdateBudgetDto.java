package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.Month;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import kotlin.OptionalExpectation;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class UpdateBudgetDto {

    @Getter
    @Positive
    private BigDecimal limitAmount;

    @Setter
    @Getter
    private Month month;

    @Setter
    @Getter
    private int categoryId;
}
