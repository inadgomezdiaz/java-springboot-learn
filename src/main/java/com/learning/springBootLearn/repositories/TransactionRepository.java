package com.learning.springBootLearn.repositories;

import com.learning.springBootLearn.entities.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction,Integer>  {

    Optional<Transaction> findByIdAndUserId(int id, int userId);
    Page<Transaction> findAllByUserIdPageable(int userId, Pageable pageable);
}
