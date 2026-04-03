package com.webprogramming.restapi.dto;

import lombok.Data;

@Data
public class TransferRequest {
    private String fromAcc;
    private String toAcc;
    private double amount;
    private String mode;
    private String branchCode;
}