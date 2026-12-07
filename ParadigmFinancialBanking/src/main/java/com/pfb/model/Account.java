package com.pfb.model;

public class Account {
    private int accountId;
    private int customerId;
    private String accountType;
    private double balance;

    public Account(int accountId, int customerId, String accountType, double balance) {
        this.accountId = accountId; // Primary Key
        this.customerId = customerId; //Foreign Key
        this.accountType = accountType; 
        this.balance = balance;
    } 

    //getters
    public int getAccountId() {
        return accountId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getAccountType(){
        return accountType;
    }

    public double getBalance() {
        return balance;
    }

    //setters
    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
