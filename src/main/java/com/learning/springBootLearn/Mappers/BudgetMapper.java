package com.learning.springBootLearn.Mappers;

import com.learning.springBootLearn.dto.CreateBudgetDto;
import com.learning.springBootLearn.dto.ResponseBudgetDto;
import com.learning.springBootLearn.entities.Budget;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.User;
import org.springframework.stereotype.Component;

@Component
public class BudgetMapper {

    public Budget fromDtoToEntity(CreateBudgetDto createBudgetDto, User user, Category category) {
        return new Budget(
            createBudgetDto.getLimitAmount(),
            createBudgetDto.getMonth(),
            user,
            category
        );
    }
    public ResponseBudgetDto fromEntityToResponseDto(Budget budget) {
        return new ResponseBudgetDto(
            budget.getLimitAmount(),
            budget.getMonth(),
            budget.getId(),
            budget.getCategory().getName()
        );
    }
}
