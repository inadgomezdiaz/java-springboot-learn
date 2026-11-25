package com.learning.springBootLearn.dto;

import com.learning.springBootLearn.enums.Month;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class ResponseBudgetDto {
    @Getter
    private int id;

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
    private String category;;

    public ResponseBudgetDto(BigDecimal limitAmount, Month month, int id, String category) {
        this.limitAmount = limitAmount;
        this.month = month;
        this.id = id;
        this.category=category;
    }
}
