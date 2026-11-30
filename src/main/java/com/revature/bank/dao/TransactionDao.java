package com.revature.bank.dao;

import com.revature.bank.model.Transaction;

import java.util.List;

public interface TransactionDao {
    List<Transaction> getTransactions(int accountNumber);
    Transaction saveTransaction(Transaction transaction);
}
