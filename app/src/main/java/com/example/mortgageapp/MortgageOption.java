package com.example.mortgageapp;

public class MortgageOption {
    private long id;
    private long userId;
    private double borrowAmount;
    private double depositAmount;
    private int mortgageYears;
    private double monthlyPayment;
    private double totalPaid;
    private double interestRateUsed;

    public MortgageOption(long id, long userId, double borrowAmount, double depositAmount,
                          int mortgageYears, double monthlyPayment, double totalPaid,
                          double interestRateUsed) {
        this.id = id;
        this.userId = userId;
        this.borrowAmount = borrowAmount;
        this.depositAmount = depositAmount;
        this.mortgageYears = mortgageYears;
        this.monthlyPayment = monthlyPayment;
        this.totalPaid = totalPaid;
        this.interestRateUsed = interestRateUsed;
    }

    // Getters
    public long getId() { return id; }
    public long getUserId() { return userId; }
    public double getBorrowAmount() { return borrowAmount; }
    public double getDepositAmount() { return depositAmount; }
    public int getMortgageYears() { return mortgageYears; }
    public double getMonthlyPayment() { return monthlyPayment; }
    public double getTotalPaid() { return totalPaid; }
    public double getInterestRateUsed() { return interestRateUsed; }

    public void setId(long id) { this.id = id; }
    public void setUserId(long userId) { this.userId = userId; }
    public void setBorrowAmount(double borrowAmount) { this.borrowAmount = borrowAmount; }
    public void setDepositAmount(double depositAmount) { this.depositAmount = depositAmount; }
    public void setMortgageYears(int mortgageYears) { this.mortgageYears = mortgageYears; }
    public void setMonthlyPayment(double monthlyPayment) { this.monthlyPayment = monthlyPayment; }
    public void setTotalPaid(double totalPaid) { this.totalPaid = totalPaid; }
    public void setInterestRateUsed(double interestRateUsed) { this.interestRateUsed = interestRateUsed; }
}