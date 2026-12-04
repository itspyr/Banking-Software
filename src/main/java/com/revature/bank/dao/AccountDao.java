package com.revature.bank.dao;

import com.revature.bank.model.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountDao {
    Account saveAccount(Account account);
    List<Account> viewAccounts(int customerId);
    BigDecimal findAccountBalance(int accountNumber);
    Account findByAccountNumber(int accountNumber);
    void changeAccountStatus(int accountNumber, String status);

    // deposit or withdrawal: new balance + transaction row in ONE database transaction
    void applyTransaction(int accountNumber, String type, BigDecimal amount, BigDecimal newBalance);

    // transfer: both balances + both transaction rows in ONE database transaction
    void transfer(int fromAccount, int toAccount, BigDecimal amount,
                  BigDecimal fromNewBalance, BigDecimal toNewBalance, Integer employeeId);
}
