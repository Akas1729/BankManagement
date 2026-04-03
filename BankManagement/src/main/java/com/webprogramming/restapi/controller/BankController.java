package com.webprogramming.restapi.controller;

import com.webprogramming.restapi.dto.WithdrawRequest;
import com.webprogramming.restapi.entity.*;
import com.webprogramming.restapi.service.BankService;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    //  ACCOUNT CREATION
    @PostMapping("/create")
    public ResponseEntity<String> createAccount(@RequestBody Account account) {
        String message = bankService.createAccountSafe(account);
        return ResponseEntity.ok(message);
    }

    //  GET ALL ACCOUNTS
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(bankService.getAllAccounts());
    }

    //  GET BALANCE
    @GetMapping("/{accountNo}/balance")
    public ResponseEntity<Double> getBalance(@PathVariable String accountNo) {
        return ResponseEntity.ok(bankService.getAccountCurrentBalance(accountNo));
    }

    //  TRANSACTIONS AND HISTORY
    @GetMapping("/{accountNo}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountNo) {
        return ResponseEntity.ok(bankService.getTransactions(accountNo));
    }

    @GetMapping("/{accountNo}/history")
    public ResponseEntity<List<BalanceHistory>> getBalanceHistory(@PathVariable String accountNo) {
        return ResponseEntity.ok(bankService.getBalanceHistory(accountNo));
    }

    //  DEPOSIT
    @PostMapping("/deposit")
    public ResponseEntity<Account> deposit(@RequestBody TransactionRequest request) {
        Account account = bankService.depositWithHistory(
                request.getAccountNo(),
                request.getAmount(),
                request.getFromAcc(),
                request.getMode(),
                request.getTransactionType()
        );
        return ResponseEntity.ok(account);
    }

    //  WITHDRAW
    @PostMapping("/withdraw")
    public ResponseEntity<Account> withdraw(@RequestBody WithdrawRequest request) {
        Account account = bankService.withdrawWithHistory(
                request.getAccountNo(),
                request.getAmount(),
                request.getMode(),
                request.getTransactionType()
        );
        return ResponseEntity.ok(account);
    }

    //  TRANSFER
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferRequest request) {
        bankService.transferWithHistory(
                request.getFromAccNo(),
                request.getToAccNo(),
                request.getAmount(),
                request.getMode(),
                request.getTransactionType()
        );
        return ResponseEntity.ok("Transfer successful....");
    }

    //  REQUEST CLASSES
    @Data
    public static class TransactionRequest {
        private String accountNo;
        private double amount;
        private String fromAcc;
        private String toAcc;
        private TransactionMode mode;
        private TransactionType transactionType;
    }

    @Data
    public static class TransferRequest {
        private String fromAccNo;
        private String toAccNo;
        private double amount;
        private TransactionMode mode;
        private TransactionType transactionType;
    }
    @Data
    public static class WithdrawRequest {
        private String accountNo;
        private double amount;
        private TransactionMode mode;
        private TransactionType transactionType;
    }
}
