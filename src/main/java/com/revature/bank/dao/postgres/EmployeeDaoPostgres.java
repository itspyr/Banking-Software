package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.EmployeeDao;
import com.revature.bank.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDaoPostgres implements EmployeeDao {

    // US-19: employee login, find an employee by email (returns null if not found)
    @Override
    public Employee findByEmail(String email) {
        try (Connection conn = ConnectionFactory.getConnection()) {
            String sql = "SELECT * FROM employees WHERE email = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Employee(
                        rs.getInt("employee_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password_hash")
                );
            }
        } catch (SQLException e) {
            System.out.println("Failed to find employee. " + e.getMessage());
        }
        return null;
    }
}