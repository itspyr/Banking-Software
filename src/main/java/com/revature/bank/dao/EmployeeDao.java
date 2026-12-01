package com.revature.bank.dao;

import com.revature.bank.model.Employee;

public interface EmployeeDao {
    Employee findByEmail(String email);
}