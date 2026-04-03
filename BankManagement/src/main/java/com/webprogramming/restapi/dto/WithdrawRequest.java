package com.webprogramming.restapi.dto;

import lombok.Data;

@Data
public class WithdrawRequest {
    private String accountNo;
    private double amount;
    private String toAcc;
    private String mode;
    private String branchCode;

}