package com.webprogramming.restapi.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import com.webprogramming.restapi.entity.Transaction;
import lombok.Data;


import java.util.List;

@Entity
@Data
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String accountNo;
    private String phoneNo;

    @Column(unique = true)
    private String pan;

    @Column(name = "aadhar_no", unique = true)
    private String aadharNo;

    private String address;

    @Column(nullable = false)
    private double balance;

    private String branchCode;

    @OneToMany(mappedBy = "account",cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Transaction> transactions;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<BalanceHistory> balanceHistories;
}
