package com.revature.bank.model;

import java.math.BigDecimal;

public class Account {
    private int accountNumber;
    private BigDecimal accountBalance;
    private String status;
    private String accountType;
    private int customerId;

    // full constructor, used when loading an EXISTING account
    public Account(int accountNumber, BigDecimal accountBalance, String status, String accountType, int customerId) {
        this.accountNumber = accountNumber;
        this.accountBalance = accountBalance;
        this.status = status;
        this.accountType = accountType;
        this.customerId = customerId;
    }
    // constructor used when a customer opens a new account
    // (no account number yet, Postgres assigns it)
    public Account(String accountType, int customerId) {
        this.accountType = accountType;
        this.customerId = customerId;
        this.accountBalance = BigDecimal.ZERO;
        this.status = "ACTIVE";
    }
    public int getAccountNumber() {
        return accountNumber;
    }
    
    public BigDecimal getAccountBalance() {
        return accountBalance;
    }
    
    public void setAccountBalance(BigDecimal accountBalance) {
        this.accountBalance = accountBalance;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public int getCustomerId() {
        return customerId;
    }

    @Override
    public String toString() {
        return "Account #" + accountNumber + " | " + accountType + " | Balance: $" + accountBalance + " | " + status;
    }

}
