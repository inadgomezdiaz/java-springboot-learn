package com.learning.springBootLearn.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Table(name="transactions")
@Entity
public class Transaction {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    @Column(nullable = false)
    @Getter
    private int id;

    @Column(nullable = false)
    @Getter
    @Setter
    private double amount;

    @Column(nullable = false)
    @Getter
    @Setter
    private String description;

    @Column(nullable = false)
    @Getter
    @Setter
    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @Getter
    @Setter
    private User user;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    @Getter
    @Setter
    private Category category;

    protected Transaction() {
    }

    public Transaction( double amount, String description, LocalDate date, User user, Category category) {
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.user = user;
        this.category = category;
    }

}
