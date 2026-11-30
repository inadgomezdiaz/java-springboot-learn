package com.learning.springBootLearn.repositories;

import com.learning.springBootLearn.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    @Query("SELECT c FROM Category c WHERE c.user.id = :userId OR c.user IS NULL")
    List<Category>  findAvailableCategories(@Param("userId") int userId);
    boolean existsByNameAndUserId(String name, Integer userId);
}
