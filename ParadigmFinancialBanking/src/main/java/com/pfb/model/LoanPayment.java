package com.pfb.model;

import java.time.LocalDate;

public class LoanPayment {
    private int paymentId;
    private int loanId;
    private LocalDate paymentDate;
    private double amount;

    public LoanPayment(int paymentId, int loanId, LocalDate paymentDate, double amount) {
        this.paymentId = paymentId; // Primary Key
        this.loanId = loanId; // Foreign Key
        this.paymentDate = paymentDate;
        this.amount = amount;
    }
    
    public int getPaymentId() {
        return paymentId;
    }
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }
    public int getLoanId() {
        return loanId;
    }
    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }
    public LocalDate getPaymentDate() {
        return paymentDate;
    }
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }
    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }

    
}
