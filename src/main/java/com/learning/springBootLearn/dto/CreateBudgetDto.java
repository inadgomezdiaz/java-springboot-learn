package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.Month;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class CreateBudgetDto {

    @Getter
    @NotNull
    @Positive
    private BigDecimal limitAmount;

    @Setter
    @Getter
    @NotNull
    private Month month;

    @Setter
    @Getter
    @NotNull
    private int categoryId;

    public CreateBudgetDto() {
    }

    public CreateBudgetDto(BigDecimal limitAmount, Month month) {
        this.limitAmount = limitAmount;
        this.month = month;
    }

}
