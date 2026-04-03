package com.webprogramming.restapi.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class BalanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id")
    @JsonBackReference
    private Account account;

    private String accountNo;
    private double oldBalance;
    private double creditedAmount;
    private double debitedAmount;
    private double currentBalance;
    private String mode;
    private String transactionType;
    private LocalDateTime date;

   }