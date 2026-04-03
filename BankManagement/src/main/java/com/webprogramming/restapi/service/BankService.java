package com.webprogramming.restapi.service;

import com.webprogramming.restapi.entity.*;
import com.webprogramming.restapi.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BankService {

    private final AccountRepository accountRepository;
    private final AccountBalanceRepository accountBalanceRepository;
    private final TransactionRepository transactionRepository;
    private final OnlineTransactionRepository onlineTransactionRepository;
    private final OfflineTransactionRepository offlineTransactionRepository;
    private final BalanceHistoryRepository balanceHistoryRepository;

    public BankService(AccountRepository accountRepository,
                       AccountBalanceRepository accountBalanceRepository,
                       TransactionRepository transactionRepository,
                       OnlineTransactionRepository onlineTransactionRepository,
                       OfflineTransactionRepository offlineTransactionRepository,
                       BalanceHistoryRepository balanceHistoryRepository) {
        this.accountRepository = accountRepository;
        this.accountBalanceRepository = accountBalanceRepository;
        this.transactionRepository = transactionRepository;
        this.onlineTransactionRepository = onlineTransactionRepository;
        this.offlineTransactionRepository = offlineTransactionRepository;
        this.balanceHistoryRepository = balanceHistoryRepository;
    }

    //  ACCOUNT CREATION
    @Transactional
    public String createAccountSafe(Account account) {
        if (accountRepository.findByAccountNo(account.getAccountNo()).isPresent()) {
            return "Account number already exists: " + account.getAccountNo();
        }
        if (account.getAadharNo() != null && !account.getAadharNo().trim().isEmpty() &&
                accountRepository.findByAadharNo(account.getAadharNo()).isPresent()) {
            return "Aadhaar number already exists: " + account.getAadharNo();
        }
        if (account.getPan() != null && !account.getPan().trim().isEmpty() &&
                accountRepository.findByPan(account.getPan()).isPresent()) {
            return "PAN number already exists: " + account.getPan();
        }
        if (account.getBalance() < 0) account.setBalance(0.0);

        accountRepository.save(account);

        AccountBalance accBalance = new AccountBalance();
        accBalance.setAccountNo(account.getAccountNo());
        accBalance.setCurrentBalance(account.getBalance());
        accBalance.setLastUpdated(LocalDateTime.now());
        accountBalanceRepository.save(accBalance);
        saveBalanceHistory(account, 0.0, 0.0, 0.0, account.getBalance(),
                TransactionType.DEPOSIT, TransactionMode.CASH);

        return "Account created successfully: " + account.getAccountNo();
    }

    //  DEPOSIT
    @Transactional
    public Account depositWithHistory(String accountNo, double amount, String fromAcc,
                                      TransactionMode mode, TransactionType type) {

        Account account = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNo));

        double oldBalance = account.getBalance();
        double newBalance = oldBalance + amount;
        account.setBalance(newBalance);
        accountRepository.save(account);

        accountBalanceRepository.findByAccountNo(accountNo).ifPresent(accBalance -> {
            accBalance.setCurrentBalance(newBalance);
            accBalance.setLastUpdated(LocalDateTime.now());
            accountBalanceRepository.save(accBalance);
        });

        //  Handle Transaction Mode
        String actualFromAcc;
        String actualToAcc = accountNo;
        if (mode == TransactionMode.OFFLINE || mode == TransactionMode.CASH) {
            actualFromAcc = "BANK";
        } else if (mode == TransactionMode.ONLINE || mode == TransactionMode.UPI) {
            actualFromAcc = fromAcc != null && !fromAcc.isEmpty() ? fromAcc : accountNo;
            accountRepository.findByAccountNo(actualFromAcc)
                    .orElseThrow(() -> new RuntimeException("Source account not found: " + actualFromAcc));
        } else {
            actualFromAcc = "BANK";
        }

        Transaction centralTx = new Transaction();
        centralTx.setAccount(account);
        centralTx.setAmount(amount);
        centralTx.setType(TransactionType.DEPOSIT);
        centralTx.setMode(mode);
        centralTx.setFromAccountNo(actualFromAcc);
        centralTx.setToAccountNo(actualToAcc);
        centralTx.setDate(LocalDateTime.now());
        centralTx.setBalanceBeforeTransaction(oldBalance);
        centralTx.setBalanceAfterTransaction(newBalance);
        transactionRepository.save(centralTx);

        saveModeTransaction(mode, centralTx, actualFromAcc, actualToAcc, amount, type, newBalance);
        saveBalanceHistory(account, oldBalance, amount, 0.0, newBalance, type, mode);

        return account;
    }

    //  WITHDRAW
    @Transactional
    public Account withdrawWithHistory(String accountNo, double amount,
                                       TransactionMode mode, TransactionType type) {

        Account account = accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNo));

        if (account.getBalance() < amount)
            throw new RuntimeException("Insufficient balance");

        double oldBalance = account.getBalance();
        double newBalance = oldBalance - amount;
        account.setBalance(newBalance);
        accountRepository.save(account);

        accountBalanceRepository.findByAccountNo(accountNo).ifPresent(accBalance -> {
            accBalance.setCurrentBalance(newBalance);
            accBalance.setLastUpdated(LocalDateTime.now());
            accountBalanceRepository.save(accBalance);
        });


        String actualFromAcc = accountNo;
        String actualToAcc;
        switch (mode) {
            case ATM -> actualToAcc = "ATM";
            case CASH, OFFLINE -> actualToAcc = "BANK";
            case ONLINE, UPI -> actualToAcc = "BANK";
            default -> throw new IllegalArgumentException("Invalid transaction mode: " + mode);
        }

        Transaction centralTx = new Transaction();
        centralTx.setAccount(account);
        centralTx.setAmount(amount);
        centralTx.setType(TransactionType.WITHDRAW);
        centralTx.setMode(mode);
        centralTx.setFromAccountNo(actualFromAcc);
        centralTx.setToAccountNo(actualToAcc);
        centralTx.setDate(LocalDateTime.now());
        centralTx.setBalanceBeforeTransaction(oldBalance);
        centralTx.setBalanceAfterTransaction(newBalance);
        transactionRepository.save(centralTx);

        saveModeTransaction(mode, centralTx, actualFromAcc, actualToAcc, amount, type, newBalance);
        saveBalanceHistory(account, oldBalance, 0.0, amount, newBalance, type, mode);

        return account;
    }


    //  TRANSFER
    @Transactional
    public void transferWithHistory(String fromAccNo, String toAccNo, double amount,
                                    TransactionMode mode, TransactionType type) {

        Account fromAcc = accountRepository.findByAccountNo(fromAccNo)
                .orElseThrow(() -> new RuntimeException("Source account not found: " + fromAccNo));
        Account toAcc = accountRepository.findByAccountNo(toAccNo)
                .orElseThrow(() -> new RuntimeException("Destination account not found: " + toAccNo));

        if (fromAcc.getBalance() < amount)
            throw new RuntimeException("Insufficient balance");

        double fromOldBalance = fromAcc.getBalance();
        double toOldBalance = toAcc.getBalance();
        double fromNewBalance = fromOldBalance - amount;
        double toNewBalance = toOldBalance + amount;

        fromAcc.setBalance(fromNewBalance);
        toAcc.setBalance(toNewBalance);
        accountRepository.save(fromAcc);
        accountRepository.save(toAcc);

        // Debit Transaction
        Transaction debitTx = new Transaction();
        debitTx.setAccount(fromAcc);
        debitTx.setAmount(amount);
        debitTx.setType(TransactionType.TRANSFER);
        debitTx.setMode(mode);
        debitTx.setFromAccountNo(fromAccNo);
        debitTx.setToAccountNo(toAccNo);
        debitTx.setDate(LocalDateTime.now());
        debitTx.setBalanceBeforeTransaction(fromOldBalance);
        debitTx.setBalanceAfterTransaction(fromNewBalance);
        transactionRepository.save(debitTx);

        // Credit Transaction
        Transaction creditTx = new Transaction();
        creditTx.setAccount(toAcc);
        creditTx.setAmount(amount);
        creditTx.setType(TransactionType.TRANSFER);
        creditTx.setMode(mode);
        creditTx.setFromAccountNo(fromAccNo);
        creditTx.setToAccountNo(toAccNo);
        creditTx.setDate(LocalDateTime.now());
        creditTx.setBalanceBeforeTransaction(toOldBalance);
        creditTx.setBalanceAfterTransaction(toNewBalance);
        transactionRepository.save(creditTx);

        saveModeTransaction(mode, debitTx, fromAccNo, toAccNo, amount, type, fromNewBalance);
        saveModeTransaction(mode, creditTx, fromAccNo, toAccNo, amount, type, toNewBalance);

        saveBalanceHistory(fromAcc, fromOldBalance, 0.0, amount, fromNewBalance, type, mode);
        saveBalanceHistory(toAcc, toOldBalance, amount, 0.0, toNewBalance, type, mode);
    }

    //  SAVE BALANCE HISTORY
    private void saveBalanceHistory(Account account, double oldBalance, double credited, double debited,
                                    double newBalance, TransactionType type, TransactionMode mode) {
        BalanceHistory bh = new BalanceHistory();
        bh.setAccount(account);
        bh.setAccountNo(account.getAccountNo());
        bh.setOldBalance(oldBalance);
        bh.setCreditedAmount(credited);
        bh.setDebitedAmount(debited);
        bh.setCurrentBalance(newBalance);
        bh.setTransactionType(type.name());
        bh.setMode(mode.name());
        bh.setDate(LocalDateTime.now());
        balanceHistoryRepository.save(bh);
    }

    //  SAVE ONLINE / OFFLINE TRANSACTION
    private void saveModeTransaction(TransactionMode mode, Transaction centralTx, String fromAcc, String toAcc,
                                     double amount, TransactionType type, double accountBalance) {

        if (mode == TransactionMode.ONLINE || mode == TransactionMode.UPI) {
            OnlineTransaction onlineTx = new OnlineTransaction();
            onlineTx.setTransaction(centralTx);
            onlineTx.setFromAccount(fromAcc);
            onlineTx.setToAccount(toAcc);
            onlineTx.setType(type.name());
            onlineTx.setDate(LocalDateTime.now());
            onlineTx.setCurrentBalance(accountBalance); // save balance
            onlineTransactionRepository.save(onlineTx);
        }
        else if (mode == TransactionMode.OFFLINE || mode == TransactionMode.CASH) {
            OfflineTransaction offlineTx = new OfflineTransaction();
            offlineTx.setTransaction(centralTx);
            offlineTx.setFromAccountNo(fromAcc);
            offlineTx.setToAccountNo(toAcc);
            offlineTx.setDate(LocalDateTime.now());
            offlineTx.setCurrentBalance(accountBalance); // save balance
            offlineTransactionRepository.save(offlineTx);
        }
    }

    //  UTILITY
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public double getAccountCurrentBalance(String accountNo) {
        return accountRepository.findByAccountNo(accountNo)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNo))
                .getBalance();
    }

    public List<Transaction> getTransactions(String accountNo) {
        return transactionRepository.findByAccount_AccountNo(accountNo);
    }

    public List<BalanceHistory> getBalanceHistory(String accountNo) {
        return balanceHistoryRepository.findByAccountNo(accountNo);
    }
}
