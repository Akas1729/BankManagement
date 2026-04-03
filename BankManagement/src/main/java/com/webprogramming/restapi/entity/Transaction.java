package com.webprogramming.restapi.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id")
    @JsonBackReference
    private Account account;

    private double amount;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TransactionMode mode;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TransactionType type;

    @Column(name="from_account_no")
    private String fromAccountNo;
    @Column(name="to_account_no")
    private String toAccountNo;


    private LocalDateTime date;

    @Column(name="balance_before_transaction")
    private double balanceBeforeTransaction;
    @Column(name="current_balance")
    private double balanceAfterTransaction;
}