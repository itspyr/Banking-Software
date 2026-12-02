package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.TransactionDao;
import com.revature.bank.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransactionDaoPostgres implements TransactionDao {

    // US-16/18: transaction history for one account, newest first
    @Override
    public List<Transaction> getTransactions(int accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                transactions.add(new Transaction(
                        rs.getInt("transaction_id"),
                        rs.getInt("account_id"),
                        rs.getString("type"),
                        rs.getBigDecimal("amount"),
                        rs.getBigDecimal("balance_after"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getObject("initiated_by_employee_id", Integer.class)
                ));
            }
        } catch (SQLException e) {
            System.out.println("Failed to load transactions. " + e.getMessage());
        }
        return transactions;
    }

    // US-10/11/13: save a record of every deposit, withdrawal or transfer
    @Override
    public Transaction saveTransaction(Transaction transaction) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "INSERT INTO transactions (account_id, type, amount, balance_after, initiated_by_employee_id) "
                    + "VALUES (?, ?, ?, ?, ?) RETURNING transaction_id, created_at";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, transaction.getAccountId());
            ps.setString(2, transaction.getType());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setBigDecimal(4, transaction.getBalanceAfter());
            if (transaction.getInitiatedByEmployeeId() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, transaction.getInitiatedByEmployeeId());
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                transaction.setTransactionId(rs.getInt("transaction_id"));
                transaction.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                return transaction;
            }
        } catch (SQLException e) {
            System.out.println("Failed to save transaction. " + e.getMessage());
        }
        return null;
    }
}