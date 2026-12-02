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
import java.util.ArrayList;
import java.util.List;

public class AccountDaoPostgres implements AccountDao {

    // US-05/06: open a checking or savings account (Postgres gives back the new number)
    @Override
    public Account saveAccount(Account account) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "INSERT INTO accounts (account_balance, status, account_type, customer_id) "
                    + "VALUES (?, ?, ?, ?) RETURNING account_number";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setBigDecimal(1, account.getAccountBalance());
            ps.setString(2, account.getStatus());
            ps.setString(3, account.getAccountType());
            ps.setInt(4, account.getCustomerId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return findByAccountNumber(rs.getInt("account_number"));
            }
        } catch (SQLException e) {
            System.out.println("Failed to open account. " + e.getMessage());
        }
        return null;
    }

    // US-07: view all my accounts
    @Override
    public List<Account> viewAccounts(int customerId) {
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM accounts WHERE customer_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                accounts.add(new Account(
                        rs.getInt("account_number"),
                        rs.getBigDecimal("account_balance"),
                        rs.getString("status"),
                        rs.getString("account_type"),
                        rs.getInt("customer_id")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Failed to load accounts. " + e.getMessage());
        }
        return accounts;
    }

    // US-08: view balance
    @Override
    public BigDecimal findAccountBalance(int accountNumber) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM accounts WHERE account_number = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("account_balance");
            }
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        return null;
    }

    // find one account by its number (returns null if not found)
    @Override
    public Account findByAccountNumber(int accountNumber) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM accounts WHERE account_number = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(
                        rs.getInt("account_number"),
                        rs.getBigDecimal("account_balance"),
                        rs.getString("status"),
                        rs.getString("account_type"),
                        rs.getInt("customer_id")
                );
            }
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        return null;
    }

    // US-09 close, US-24 freeze/unfreeze: change status (ACTIVE / FROZEN / CLOSED)
    @Override
    public void changeAccountStatus(int accountNumber, String status) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "UPDATE accounts SET status = ? WHERE account_number = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Failed to change status. " + e.getMessage());
        }
    }

    // US-10/11: deposit and withdraw save the new balance here
    @Override
    public void updateBalance(int accountNumber, BigDecimal newBalance) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "UPDATE accounts SET account_balance = ? WHERE account_number = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Failed to update balance. " + e.getMessage());
        }
    }

    // US-13/15: transfer between accounts (one JDBC transaction: all or nothing)
    // US-13/15/22: transfer between accounts (one JDBC transaction: all or nothing)
    @Override
    public void transfer(int fromAccount, int toAccount, BigDecimal amount,
                         BigDecimal fromNewBalance, BigDecimal toNewBalance, Integer employeeId) {
        String updateSql = "UPDATE accounts SET account_balance = ? WHERE account_number = ?";
        String txSql = "INSERT INTO transactions (account_id, type, amount, balance_after, initiated_by_employee_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement up = conn.prepareStatement(updateSql);
                 PreparedStatement tx = conn.prepareStatement(txSql)) {
                up.setBigDecimal(1, fromNewBalance);
                up.setInt(2, fromAccount);
                up.executeUpdate();

                up.setBigDecimal(1, toNewBalance);
                up.setInt(2, toAccount);
                up.executeUpdate();

                tx.setInt(1, fromAccount);
                tx.setString(2, "TRANSFER_OUT");
                tx.setBigDecimal(3, amount);
                tx.setBigDecimal(4, fromNewBalance);
                tx.setObject(5, employeeId, java.sql.Types.INTEGER);
                tx.executeUpdate();

                tx.setInt(1, toAccount);
                tx.setString(2, "TRANSFER_IN");
                tx.setBigDecimal(3, amount);
                tx.setBigDecimal(4, toNewBalance);
                tx.setObject(5, employeeId, java.sql.Types.INTEGER);
                tx.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transfer failed. No money was moved.", e);
        }
    }
}
