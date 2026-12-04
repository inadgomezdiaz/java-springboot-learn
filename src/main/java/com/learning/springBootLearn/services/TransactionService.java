package com.learning.springBootLearn.services;

import com.learning.springBootLearn.Mappers.TransactionMapper;
import com.learning.springBootLearn.constants.ErrorMessages;
import com.learning.springBootLearn.dto.CreateTransactionDto;
import com.learning.springBootLearn.dto.TransactionResponseDto;
import com.learning.springBootLearn.dto.UpdateTransactionDto;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.Transaction;
import com.learning.springBootLearn.entities.User;
import com.learning.springBootLearn.exceptions.ResourceNotFoundException;
import com.learning.springBootLearn.repositories.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final TransactionMapper transactionMapper;

    public TransactionService(TransactionRepository transactionRepository, CategoryService categoryService, TransactionMapper transactionMapper){
        this.transactionRepository=transactionRepository;
        this.categoryService=categoryService;
        this.transactionMapper=transactionMapper;
    }

    public TransactionResponseDto createTransaction(CreateTransactionDto transaction, User user){
        Category category = categoryService.getCategoryById(transaction.getCategoryId());
        Transaction transactionEntity = transactionMapper.fromDtoToEntity(transaction, user, category);
        Transaction savedTransaction =  transactionRepository.save(transactionEntity);
        return transactionMapper.fromEntityToResponseDto(savedTransaction);
    }

    public TransactionResponseDto getTransactionById(int id, User user){
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(String.format(ErrorMessages.TRANSACTION_NOT_FOUND, id)));
        return transactionMapper.fromEntityToResponseDto(transaction);
    }
    public Page<TransactionResponseDto> getTransactionsByUser(User user, Pageable pageable){
        return transactionRepository.findAllByUserIdPageable(user.getId(), pageable)
                .map(transactionMapper::fromEntityToResponseDto);
    }

    public TransactionResponseDto updateTransaction(int id, UpdateTransactionDto transaction, User user){
        Transaction existingTransaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(String.format(ErrorMessages.TRANSACTION_NOT_FOUND, id)));


        if (transaction.getDate() != null) {
            existingTransaction.setDate(transaction.getDate());
        }
        if (transaction.getAmount() >= 0) {
            existingTransaction.setAmount(transaction.getAmount());
        }
        if (transaction.getType() != null) {
            existingTransaction.setType(transaction.getType());
        }
        if (transaction.getDescription() != null) {
            existingTransaction.setDescription(transaction.getDescription());
        }
        if(transaction.getCategoryId() != 0) {
            Category category = categoryService.getCategoryById(transaction.getCategoryId());
            existingTransaction.setCategory(category);
        }

        Transaction updatedTransaction = transactionRepository.save(existingTransaction);
        return transactionMapper.fromEntityToResponseDto(updatedTransaction);
    }
    public void deleteTransaction(int id, User user){
        transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(String.format(ErrorMessages.TRANSACTION_NOT_FOUND, id)));
        transactionRepository.deleteById(id);
    }

}
