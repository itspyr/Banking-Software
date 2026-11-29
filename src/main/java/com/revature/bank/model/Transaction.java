package com.revature.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int accountId;
    private String type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime createdAt;
    private Integer initiatedByEmployeeId;

    public Transaction(int transactionId, int accountId, String type, BigDecimal amount, BigDecimal balanceAfter,
                       LocalDateTime createdAt, Integer initiatedByEmployeeId) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.createdAt = createdAt;
        this.initiatedByEmployeeId = initiatedByEmployeeId;
    }

    public Transaction(int accountId, String type, BigDecimal amount, BigDecimal balanceAfter) {
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }


    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getInitiatedByEmployeeId() {
        return initiatedByEmployeeId;
    }

    public void setInitiatedByEmployeeId(Integer initiatedByEmployeeId) {
        this.initiatedByEmployeeId = initiatedByEmployeeId;
    }

    @Override
    public String toString() {
        return "#" + transactionId + " | " + type + " | " + "$" + amount + " | Balance after: $" + balanceAfter + " | " + createdAt;
    }

}
