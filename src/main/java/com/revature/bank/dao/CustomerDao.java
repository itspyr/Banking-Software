package com.revature.bank.dao;

import com.revature.bank.model.Customer;

public interface CustomerDao {
    Customer findByEmail(String email);
    Customer findById(int customerId);
    Customer save(Customer customer);
    Customer update(Customer customer);
}