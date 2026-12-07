package com.pfb.model;

import java.time.LocalDate;

public class Loan {
    private int loanId;
    private double interestRate;
    private String loanType;
    private int accountId;
    private int processorId; // employee_id of the employee who granted the loan
    private String processorName;
    private LocalDate startDate;
    private double amount;
    private double amountPaid; // calculated from LoanPayment, see getAmountPaid()

    public Loan(int loanId, double interestRate, String loanType, int accountId, int processorId, LocalDate startDate, double amount) {
        this.loanId = loanId; // Primary Key
        this.interestRate = interestRate;
        this.loanType = loanType;
        this.accountId = accountId; // Foreign Key
        this.processorId = processorId; // Foreign Key
        this.startDate = startDate;
        this.amount = amount;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getProcessorId() {
        return processorId;
    }

    public void setProcessorId(int processorId) {
        this.processorId = processorId;
    }

    public String getProcessorName() {
        return processorName;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    // Sum of all LoanPayments for this loan. Not a column: LoanDAO calculates it with SUM().
    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    // Simple (flat) interest: principal plus interest_rate percent of it, rounded to cents.
    public double getTotalDue() {
        return Math.round(amount * (1 + interestRate / 100) * 100) / 100.0;
    }

    // What the customer still owes; never below zero.
    public double getRemainingBalance() {
        return Math.max(0, Math.round((getTotalDue() - amountPaid) * 100) / 100.0);
    }

    public boolean isPaidOff() {
        return getRemainingBalance() == 0;
    }
}
