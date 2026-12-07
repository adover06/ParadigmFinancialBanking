package com.pfb.model;

import java.time.LocalDate;

public class Transaction {
    private int transactionId;
    private double amount;
    private int accountId;
    private LocalDate transactionDate;
    public Transaction(int transactionId, double amount, int accountId, LocalDate transactionDate) {
        this.transactionId = transactionId; // Primary Key
        this.amount = amount;
        this.accountId = accountId; // Foreign Key
        this.transactionDate = transactionDate;
    }
    
    public int getTransactionId() {
        return transactionId;
    }
    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }
    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }
    public int getAccountId() {
        return accountId;
    }
    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }
    public LocalDate getTransactionDate() {
        return transactionDate;
    }
    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    
}
