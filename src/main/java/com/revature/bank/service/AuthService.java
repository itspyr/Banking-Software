package com.revature.bank.service;

import com.revature.bank.dao.CustomerDao;
import com.revature.bank.dao.EmployeeDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import com.revature.bank.util.PasswordHasher;

public class AuthService {

    private static final String EMAIL_PATTERN = "^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$";
    private static final int MIN_PASSWORD = 8;

    private final CustomerDao customerDao;
    private final EmployeeDao employeeDao;

    public AuthService(CustomerDao customerDao, EmployeeDao employeeDao) {
        this.customerDao = customerDao;
        this.employeeDao = employeeDao;
    }

    // US-01, US-04
    public Customer register(String firstName, String lastName, String email,
                             String password, String phone) {
        String first = required(firstName, "First name");
        String last = required(lastName, "Last name");
        String cleanEmail = cleanEmail(email);

        if (password == null || password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD + " characters.");
        }
        String cleanPhone = (phone == null || phone.isBlank()) ? null : phone.replaceAll("[^0-9]", "");
        if (cleanPhone != null && cleanPhone.length() != 10) {
            throw new ValidationException("Phone must be 10 digits.");
        }
        if (customerDao.findByEmail(cleanEmail) != null) {
            throw new ValidationException("An account with that email already exists.");
        }

        String hash = PasswordHasher.hash(password);
        return customerDao.save(new Customer(first, last, cleanEmail, hash, cleanPhone));
    }

    // US-02
    public Customer loginCustomer(String email, String password) {
        Customer c = customerDao.findByEmail(cleanEmail(email));
        if (c == null || !PasswordHasher.matches(password, c.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }
        return c;
    }

    // US-19
    public Employee loginEmployee(String email, String password) {
        Employee e = employeeDao.findByEmail(cleanEmail(email));
        if (e == null || !PasswordHasher.matches(password, e.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }
        return e;
    }

    private String cleanEmail(String email) {
        String e = required(email, "Email").toLowerCase();
        if (!e.matches(EMAIL_PATTERN)) {
            throw new ValidationException("Enter a valid email address.");
        }
        return e;
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }
    public Customer updateProfile(Customer current, String firstName, String lastName,
                                  String email, String phone) {
        if (current == null) {
            throw new UnauthorizedException("Please log in first.");
        }
        String first = firstName == null ? current.getFirstName() : required(firstName, "First name");
        String last = lastName == null ? current.getLastName() : required(lastName, "Last name");
        String newEmail = email == null ? current.getEmail() : cleanEmail(email);

        String newPhone = current.getPhone();
        if (phone != null) {
            newPhone = phone.replaceAll("[^0-9]", "");
            if (newPhone.length() != 10) {
                throw new ValidationException("Phone must be 10 digits.");
            }
        }
        if (!newEmail.equals(current.getEmail()) && customerDao.findByEmail(newEmail) != null) {
            throw new ValidationException("An account with that email already exists.");
        }

        current.setFirstName(first);
        current.setLastName(last);
        current.setEmail(newEmail);
        current.setPhone(newPhone);
        return customerDao.update(current);
    }
}