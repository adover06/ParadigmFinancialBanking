package com.pfb.model;

import java.time.LocalDate;

// A customer's pending loan request. It becomes a Loan when an employee approves it.
public class LoanApplication {
    private int applicationId;
    private int accountId;
    private String loanType;
    private double amount;
    private LocalDate requestDate;

    public LoanApplication(int applicationId, int accountId, String loanType, double amount, LocalDate requestDate) {
        this.applicationId = applicationId; // Primary Key
        this.accountId = accountId; // Foreign Key
        this.loanType = loanType;
        this.amount = amount;
        this.requestDate = requestDate;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }
}
