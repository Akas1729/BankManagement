package com.webprogramming.restapi.dto;

import lombok.Data;

@Data
public class DepositRequest {
    private String accountNo;
    private double amount;
    private String fromAcc;
    private String mode;
    private String branchCode;

}