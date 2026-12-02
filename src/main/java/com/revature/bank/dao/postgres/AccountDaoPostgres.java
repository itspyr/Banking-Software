package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.AccountDao;
import com.revature.bank.exception.DataAccessException;
import com.revature.bank.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AccountDaoPostgres implements AccountDao {

    private static final String UPDATE_BALANCE =
            "UPDATE accounts SET account_balance = ? WHERE account_number = ?";
    private static final String INSERT_TX =
            "INSERT INTO transactions (account_id, type, amount, balance_after, initiated_by_employee_id) "
            + "VALUES (?, ?, ?, ?, ?)";

    // US-05/06: open a checking or savings account (Postgres gives back the new number)
    @Override
    public Account saveAccount(Account account) {
        String sql = "INSERT INTO accounts (account_balance, status, account_type, customer_id) "
                + "VALUES (?, ?, ?, ?) RETURNING account_number";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, account.getAccountBalance());
            ps.setString(2, account.getStatus());
            ps.setString(3, account.getAccountType());
            ps.setInt(4, account.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Account(rs.getInt("account_number"), account.getAccountBalance(),
                        account.getStatus(), account.getAccountType(), account.getCustomerId());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not open the account.", e);
        }
    }

    // US-07: view all my accounts
    @Override
    public List<Account> viewAccounts(int customerId) {
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            List<Account> accounts = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(map(rs));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load accounts.", e);
        }
    }

    // US-08: view balance (null if the account doesn't exist)
    @Override
    public BigDecimal findAccountBalance(int accountNumber) {
        Account a = findByAccountNumber(accountNumber);
        return a == null ? null : a.getAccountBalance();
    }

    // find one account by its number (null if not found)
    @Override
    public Account findByAccountNumber(int accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load the account.", e);
        }
    }

    // US-09 close, US-24/25 freeze/unfreeze
    @Override
    public void changeAccountStatus(int accountNumber, String status) {
        String sql = "UPDATE accounts SET status = ? WHERE account_number = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not change the account status.", e);
        }
    }

    // US-10/11/15: deposit or withdrawal, all or nothing
    @Override
    public void applyTransaction(int accountNumber, String type, BigDecimal amount, BigDecimal newBalance) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement(UPDATE_BALANCE);
                 PreparedStatement tx = conn.prepareStatement(INSERT_TX)) {
                up.setBigDecimal(1, newBalance);
                up.setInt(2, accountNumber);
                up.executeUpdate();

                insertTx(tx, accountNumber, type, amount, newBalance, null);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("The " + type.toLowerCase() + " failed. No money was moved.", e);
        }
    }

    // US-13/15/22: transfer between accounts, all or nothing
    @Override
    public void transfer(int fromAccount, int toAccount, BigDecimal amount,
                         BigDecimal fromNewBalance, BigDecimal toNewBalance, Integer employeeId) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement(UPDATE_BALANCE);
                 PreparedStatement tx = conn.prepareStatement(INSERT_TX)) {
                up.setBigDecimal(1, fromNewBalance);
                up.setInt(2, fromAccount);
                up.executeUpdate();

                up.setBigDecimal(1, toNewBalance);
                up.setInt(2, toAccount);
                up.executeUpdate();

                insertTx(tx, fromAccount, "TRANSFER_OUT", amount, fromNewBalance, employeeId);
                insertTx(tx, toAccount, "TRANSFER_IN", amount, toNewBalance, employeeId);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transfer failed. No money was moved.", e);
        }
    }

    // ---- helpers ----

    private void insertTx(PreparedStatement tx, int accountNumber, String type, BigDecimal amount,
                          BigDecimal balanceAfter, Integer employeeId) throws SQLException {
        tx.setInt(1, accountNumber);
        tx.setString(2, type);
        tx.setBigDecimal(3, amount);
        tx.setBigDecimal(4, balanceAfter);
        tx.setObject(5, employeeId, Types.INTEGER);
        tx.executeUpdate();
    }

    private Account map(ResultSet rs) throws SQLException {
        return new Account(
                rs.getInt("account_number"),
                rs.getBigDecimal("account_balance"),
                rs.getString("status"),
                rs.getString("account_type"),
                rs.getInt("customer_id"));
    }
}
