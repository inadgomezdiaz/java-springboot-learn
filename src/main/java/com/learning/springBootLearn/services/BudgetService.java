package com.learning.springBootLearn.services;

import com.learning.springBootLearn.Mappers.BudgetMapper;
import com.learning.springBootLearn.dto.CreateBudgetDto;
import com.learning.springBootLearn.dto.ResponseBudgetDto;
import com.learning.springBootLearn.dto.UpdateBudgetDto;
import com.learning.springBootLearn.entities.Budget;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.exceptions.ResourceNotFoundException;
import com.learning.springBootLearn.repositories.BudgetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final BudgetMapper budgetMapper;
    private final CategoryService categoryService;

    public BudgetService(BudgetRepository budgetRepository, BudgetMapper budgetMapper, CategoryService categoryService) {
        this.budgetRepository = budgetRepository;
        this.budgetMapper = budgetMapper;
        this.categoryService = categoryService;
    }

    public Budget createBudget(CreateBudgetDto budget, User user) {
        Category category = categoryService.getCategoryById(budget.getCategoryId());

        if(category.getUser().getId() != user.getId() && category.getUser() !=null) {
            throw new IllegalArgumentException("You can't create a budget for a category that does not belong to the user");
        }

        Budget budgetEntity = budgetMapper.fromDtoToEntity(budget, user, category);
        return budgetRepository.save(budgetEntity);
    }

    public List<ResponseBudgetDto> getBudgetsByUser(User user) {
        return budgetRepository.findBudgetsByUserId(user.getId()).stream()
                .map(budgetMapper::fromEntityToResponseDto).toList();
    }

    public ResponseBudgetDto getBudgetByUserId(int id, User user) {
        Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
        return budgetMapper.fromEntityToResponseDto(budget);
    }

    public Budget getBudgetById(int id) {
            return this.budgetRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + id));
    }

    public ResponseBudgetDto updateBudget(int id, UpdateBudgetDto budget, User user) throws AccessDeniedException {
        Budget budgetEntity = getBudgetById(id);
        Category categoryEntity = categoryService.getCategoryById(budget.getCategoryId());

        if (budgetEntity.getUser().getId() != user.getId()) {
            throw new AccessDeniedException("You are not the owner of this budget");
        }
        if (budget.getLimitAmount() != null) {
            budgetEntity.setLimitAmount(budget.getLimitAmount());
        }
        if (budget.getMonth() != null) {
            budgetEntity.setMonth(budget.getMonth());
        }
        if (budget.getCategoryId() != 0) {
            budgetEntity.setCategory(categoryEntity);
        }
        Budget updatedBudget = budgetRepository.save(budgetEntity);
        return budgetMapper.fromEntityToResponseDto(updatedBudget);
    }

    public void deleteBudget(int id, User user) throws AccessDeniedException {
        Budget budget = getBudgetById(id);
        if (budget.getUser().getId() != user.getId()) {
            throw new AccessDeniedException("You are not the owner of this budget");
        }
        budgetRepository.delete(budget);
    }
}
