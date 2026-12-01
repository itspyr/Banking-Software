package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.CustomerDao;
import com.revature.bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDaoPostgres implements CustomerDao {

    // US-02: login — find a customer by email (returns null if not found)
    @Override
    public Customer findByEmail(String email) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM customers WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("phone")
                );
            }
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        return null;
    }

    // find a customer by ID (returns null if not found)
    @Override
    public Customer findById(int customerId) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM customers WHERE customer_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("phone")
                );
            }
        } catch (SQLException e) {
            System.out.println("Failed to connect. " + e.getMessage());
        }
        return null;
    }

    // US-01: register a new customer (Postgres gives back the new ID)
    @Override
    public Customer save(Customer customer) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "INSERT INTO customers (first_name, last_name, email, password_hash, phone) "
                    + "VALUES (?, ?, ?, ?, ?) RETURNING customer_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getPhone());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                customer.setCustomerId(rs.getInt("customer_id"));
                return customer;
            }
        } catch (SQLException e) {
            System.out.println("Failed to save customer. " + e.getMessage());
        }
        return null;
    }

    // US-03: update profile info
    @Override
    public Customer update(Customer customer) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "UPDATE customers SET first_name = ?, last_name = ?, email = ?, "
                    + "password_hash = ?, phone = ? WHERE customer_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getPhone());
            ps.setInt(6, customer.getCustomerId());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                return customer;
            }
        } catch (SQLException e) {
            System.out.println("Failed to update customer. " + e.getMessage());
        }
        return null;
    }
}