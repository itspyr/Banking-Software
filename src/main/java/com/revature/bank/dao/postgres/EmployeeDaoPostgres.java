package com.revature.bank.dao.postgres;

import com.revature.bank.config.ConnectionFactory;
import com.revature.bank.dao.EmployeeDao;
import com.revature.bank.exception.DataAccessException;
import com.revature.bank.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDaoPostgres implements EmployeeDao {

    private static final String FIND_BY_EMAIL =
            "SELECT employee_id, first_name, last_name, email, password_hash " +
                    "FROM employees WHERE email = ?";

    @Override
    public Employee findByEmail(String email) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;   // matches CustomerDao style: null = not found
                }
                return new Employee(
                        rs.getInt("employee_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("email"),
                        rs.getString("password_hash"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not look up employee.", e);
        }
    }
}