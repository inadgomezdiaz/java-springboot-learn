package com.learning.springBootLearn.Mappers;

import com.learning.springBootLearn.dto.CreateTransactionDto;
import com.learning.springBootLearn.dto.TransactionResponseDto;
import com.learning.springBootLearn.entities.Category;
import com.learning.springBootLearn.entities.Transaction;
import com.learning.springBootLearn.entities.User;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {
    public Transaction fromDtoToEntity(CreateTransactionDto transactionDto, User user, Category category) {
        return new Transaction(
            transactionDto.getAmount(),
            transactionDto.getType(),
            transactionDto.getDescription(),
            transactionDto.getDate(),
            user,
            category
        );
    }

    public TransactionResponseDto fromEntityToResponseDto(Transaction savedTransaction) {
       return new TransactionResponseDto(
            savedTransaction.getId(),
            savedTransaction.getAmount(),
            savedTransaction.getDate(),
            savedTransaction.getType(),
            savedTransaction.getDescription(),
            savedTransaction.getCategory().getName()
        );
    }
}
