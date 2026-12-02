package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.TransactionDao;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Account;
import com.revature.bank.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AccountService {

    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    public AccountService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    // US-05/06: open checking or savings
    public Account openAccount(int customerId, String type) {
        String t = type == null ? "" : type.trim().toUpperCase();
        if (!t.equals("CHECKING") && !t.equals("SAVINGS")) {
            throw new ValidationException("Account type must be CHECKING or SAVINGS.");
        }
        return accountDao.saveAccount(new Account(t, customerId));
    }

    // US-07: view all my accounts
    public List<Account> getMyAccounts(int customerId) {
        return accountDao.viewAccounts(customerId);
    }

    // US-08: view balance
    public BigDecimal getBalance(int customerId, int accountNumber) {
        return getOwnedAccount(customerId, accountNumber).getAccountBalance();
    }

    // US-10: deposit
    public Account deposit(int customerId, int accountNumber, BigDecimal amount) {
        checkAmount(amount);
        Account acc = getOwnedAccount(customerId, accountNumber);
        checkActive(acc);
        BigDecimal newBalance = acc.getAccountBalance().add(amount);
        accountDao.updateBalance(accountNumber, newBalance);
        transactionDao.saveTransaction(new Transaction(accountNumber, "DEPOSIT", amount, newBalance));
        acc.setAccountBalance(newBalance);
        return acc;
    }

    // US-11/12: withdraw and do not let overdraft
    public Account withdraw(int customerId, int accountNumber, BigDecimal amount) {
        checkAmount(amount);
        Account acc = getOwnedAccount(customerId, accountNumber);
        checkActive(acc);
        if (acc.getAccountBalance().compareTo(amount) < 0) {
            throw new ValidationException("Insufficient funds.");
        }
        BigDecimal newBalance = acc.getAccountBalance().subtract(amount);
        accountDao.updateBalance(accountNumber, newBalance);
        transactionDao.saveTransaction(new Transaction(accountNumber, "WITHDRAWAL", amount, newBalance));
        acc.setAccountBalance(newBalance);
        return acc;
    }

    // US-16: for transaction history
    public List<Transaction> getHistory(int customerId, int accountNumber) {
        getOwnedAccount(customerId, accountNumber);
        return transactionDao.getTransactions(accountNumber);
    }
    // US-17: filter by type and/or date range; null = don't filter on it
    public List<Transaction> getHistory(int customerId, int accountNumber,
                                        String type, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("Start date must be before end date.");
        }
        String t = (type == null || type.isBlank()) ? null : type.trim().toUpperCase();
        return getHistory(customerId, accountNumber).stream()
                .filter(tx -> t == null || tx.getType().startsWith(t))
                .filter(tx -> from == null || !tx.getCreatedAt().toLocalDate().isBefore(from))
                .filter(tx -> to == null || !tx.getCreatedAt().toLocalDate().isAfter(to))
                .toList();
    }

    // US-09: close account (balance must be 0)
    public void closeAccount(int customerId, int accountNumber) {
        Account acc = getOwnedAccount(customerId, accountNumber);
        if (acc.getAccountBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new ValidationException("Withdraw the balance before closing.");
        }
        accountDao.changeAccountStatus(accountNumber, "CLOSED");
    }

    // US-13/15: transfer between my accounts or to another account
    public Account transfer(int customerId, int fromNumber, int toNumber, BigDecimal amount) {
        checkAmount(amount);
        if (fromNumber == toNumber) {
            throw new ValidationException("Can't transfer to the same account.");
        }
        Account from = getOwnedAccount(customerId, fromNumber);
        checkActive(from);
        Account to = accountDao.findByAccountNumber(toNumber);
        if (to == null) {
            throw new ValidationException("Destination account not found.");
        }
        checkActive(to);
        if (from.getAccountBalance().compareTo(amount) < 0) {
            throw new ValidationException("Insufficient funds.");
        }
        BigDecimal fromNew = from.getAccountBalance().subtract(amount);
        BigDecimal toNew = to.getAccountBalance().add(amount);
        accountDao.transfer(fromNumber, toNumber, amount, fromNew, toNew, null);
        from.setAccountBalance(fromNew);
        return from;
    }

    // ---- helpers: the rules ----
    private Account getOwnedAccount(int customerId, int accountNumber) {
        Account acc = accountDao.findByAccountNumber(accountNumber);
        if (acc == null || acc.getCustomerId() != customerId) {
            throw new ValidationException("Account not found.");
        }
        return acc;
    }

    private void checkActive(Account acc) {
        if (acc.getStatus().equals("FROZEN")) {
            throw new ValidationException("This account is frozen. Please contact the bank."); // US-26
        }
        if (acc.getStatus().equals("CLOSED")) {
            throw new ValidationException("This account is closed.");
        }
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be more than 0.");
        }
    }
}