package com.learning.springBootLearn.entities;

import com.learning.springBootLearn.enums.Month;
import jakarta.persistence.*;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Table(name = "budgets")
@Entity
public class Budget{
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false)
    private int id;

    @Column(nullable = false)
    private BigDecimal limitAmount;

    @Column(nullable = false)
    private Month month;

    @ManyToOne()
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Setter
    @ManyToOne()
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private Date createdAt;

    @Setter
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

    public Budget() {
    }

    public Budget(BigDecimal limitAmount, Month month, User user, Category category) {
        this.limitAmount = limitAmount;
        this.month = month;
        this.user = user;
        this.category = category;
    }

    public User getUser() {
        return user;
    }

    public Category getCategory() {
        return category;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setMonth(Month month) {
        this.month = month;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public int getId() {
        return id;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public Month getMonth() {
        return month;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

}
