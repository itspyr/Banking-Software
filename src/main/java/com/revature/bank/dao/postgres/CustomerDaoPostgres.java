package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.CustomerDao;
import com.revature.bank.exception.DataAccessException;
import com.revature.bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDaoPostgres implements CustomerDao {

    // US-02: login - find a customer by email (null if not found)
    @Override
    public Customer findByEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up the customer.", e);
        }
    }

    // find a customer by ID (null if not found)
    @Override
    public Customer findById(int customerId) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up the customer.", e);
        }
    }

    // US-01: register a new customer (Postgres gives back the new ID)
    @Override
    public Customer save(Customer customer) {
        String sql = "INSERT INTO customers (first_name, last_name, email, password_hash, phone) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING customer_id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getPhone());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                customer.setCustomerId(rs.getInt("customer_id"));
                return customer;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the customer.", e);
        }
    }

    // US-03: update profile info
    @Override
    public Customer update(Customer customer) {
        String sql = "UPDATE customers SET first_name = ?, last_name = ?, email = ?, "
                + "password_hash = ?, phone = ? WHERE customer_id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getPhone());
            ps.setInt(6, customer.getCustomerId());
            ps.executeUpdate();
            return customer;
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the customer.", e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("phone"));
    }
}
