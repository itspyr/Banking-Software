package com.revature.bank.service;

import com.revature.bank.dao.CustomerDao;
import com.revature.bank.dao.EmployeeDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import com.revature.bank.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock CustomerDao customerDao;
    @Mock EmployeeDao employeeDao;
    AuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AuthService(customerDao, employeeDao);
    }

    @Test
    void registerHashesPasswordAndLowercasesEmail() {
        when(customerDao.save(any())).thenAnswer(inv -> inv.getArgument(0));

        auth.register("Ty", "P", " Ty@Mail.com ", "secret123", "(910) 555-1234");

        ArgumentCaptor<Customer> saved = ArgumentCaptor.forClass(Customer.class);
        verify(customerDao).save(saved.capture());
        assertEquals("ty@mail.com", saved.getValue().getEmail());
        assertEquals("9105551234", saved.getValue().getPhone());
        assertNotEquals("secret123", saved.getValue().getPasswordHash());
        assertTrue(PasswordHasher.matches("secret123", saved.getValue().getPasswordHash()));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(customerDao.findByEmail("ty@mail.com")).thenReturn(customer("secret123"));
        assertThrows(ValidationException.class,
                () -> auth.register("Ty", "P", "ty@mail.com", "secret123", null));
        verify(customerDao, never()).save(any());
    }

    @Test
    void registerRejectsShortPassword() {
        assertThrows(ValidationException.class,
                () -> auth.register("Ty", "P", "ty@mail.com", "short", null));
        verifyNoInteractions(customerDao);
    }

    @Test
    void registerRejectsBadEmail() {
        assertThrows(ValidationException.class,
                () -> auth.register("Ty", "P", "not-an-email", "secret123", null));
    }

    @Test
    void customerLoginWorksWithRightPassword() {
        when(customerDao.findByEmail("ty@mail.com")).thenReturn(customer("secret123"));
        assertNotNull(auth.loginCustomer("TY@mail.com", "secret123"));
    }

    @Test
    void customerLoginFailsWithWrongPassword() {
        when(customerDao.findByEmail("ty@mail.com")).thenReturn(customer("secret123"));
        assertThrows(UnauthorizedException.class, () -> auth.loginCustomer("ty@mail.com", "wrong"));
    }

    @Test
    void loginFailsForUnknownEmailWithSameMessage() {
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> auth.loginCustomer("nobody@mail.com", "secret123"));
        assertEquals("Invalid email or password.", e.getMessage());
    }

    @Test
    void employeeLoginChecksEmployeeTable() {
        Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com",
                PasswordHasher.hash("Employee123!"));
        when(employeeDao.findByEmail("dana.reyes@bank.com")).thenReturn(dana);

        assertEquals(1, auth.loginEmployee("dana.reyes@bank.com", "Employee123!").getEmployeeId());
        verifyNoInteractions(customerDao);
    }

    private Customer customer(String password) {
        return new Customer(1, "Ty", "P", "ty@mail.com", PasswordHasher.hash(password), null);
    }
}