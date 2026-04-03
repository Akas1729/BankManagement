package com.webprogramming.restapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class OfflineTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "transaction_id", unique = true, nullable = false)
    private Transaction transaction;

    @Column(name = "from_account_no")
    private String fromAccountNo;

    @Column(name = "to_account_no")
    private String toAccountNo;


    @Column(name = "date")
    private LocalDateTime date;


    private double currentBalance;


}
