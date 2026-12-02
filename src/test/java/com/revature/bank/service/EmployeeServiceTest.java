package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.CustomerDao;
import com.revature.bank.dao.TransactionDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Account;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock CustomerDao customerDao;
    @Mock AccountDao accountDao;
    @Mock TransactionDao transactionDao;
    @Mock NoteService noteService;
    @Mock ActivityLogService logService;

    EmployeeService service;
    Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com", "hash");

    @BeforeEach
    void setUp() {
        service = new EmployeeService(customerDao, accountDao, transactionDao, noteService, logService);
    }

    // ---------- wire transfers ----------

    @Test
    void wireMovesMoneyWithEmployeeIdAndSavesTaggedNote() {
        stub(acct(10, "500.00", "ACTIVE"));
        stub(acct(20, "0.00", "ACTIVE"));
        when(logService.record(any(), any(), any(), anyInt(), any())).thenReturn(true);

        ActionResult r = service.wireTransfer(dana, 10, 20, new BigDecimal("100.00"),
                "Customer called in", "customer request");

        verify(accountDao).transfer(10, 20, new BigDecimal("100.00"),
                new BigDecimal("400.00"), new BigDecimal("100.00"), 1);
        verify(noteService).addNote(eq(dana), eq(10), eq("Customer called in"),
                contains("wire-transfer"), isNull());
        assertTrue(r.noteSaved());
        assertTrue(r.logSaved());
    }

    // The spec's required test: Mongo fails AFTER Postgres moved the money
    @Test
    void wireStillCompletesWhenMongoFailsAfterwards() {
        stub(acct(10, "500.00", "ACTIVE"));
        stub(acct(20, "0.00", "ACTIVE"));
        when(noteService.addNote(any(), anyInt(), any(), any(), any()))
                .thenThrow(new RuntimeException("Mongo down"));
        when(logService.record(any(), any(), any(), anyInt(), any())).thenReturn(false);

        ActionResult r = assertDoesNotThrow(() -> service.wireTransfer(dana, 10, 20,
                new BigDecimal("100.00"), "Customer called in", "customer-request"));

        verify(accountDao, times(1)).transfer(anyInt(), anyInt(), any(), any(), any(), any());
        assertFalse(r.noteSaved());   // menu will warn + offer re-entry
        assertFalse(r.logSaved());
    }

    @Test
    void wireRequiresNoteBeforeMovingMoney() {
        assertThrows(ValidationException.class, () ->
                service.wireTransfer(dana, 10, 20, BigDecimal.TEN, "   ", "customer-request"));
        verifyNoInteractions(accountDao);
    }

    @Test
    void badTagIsCaughtBeforeMovingMoney() {
        assertThrows(ValidationException.class, () ->
                service.wireTransfer(dana, 10, 20, BigDecimal.TEN, "Valid note", "123"));
        verifyNoInteractions(accountDao);
    }

    @Test
    void wireBlocksOverdraft() {
        stub(acct(10, "50.00", "ACTIVE"));
        stub(acct(20, "0.00", "ACTIVE"));
        assertThrows(ValidationException.class, () ->
                service.wireTransfer(dana, 10, 20, new BigDecimal("50.01"), "note", "general"));
        verify(accountDao, never()).transfer(anyInt(), anyInt(), any(), any(), any(), any());
    }

    @Test
    void wireFromFrozenAccountBlocked() {
        stub(acct(10, "500.00", "FROZEN"));
        stub(acct(20, "0.00", "ACTIVE"));
        assertThrows(ValidationException.class, () ->
                service.wireTransfer(dana, 10, 20, BigDecimal.TEN, "note", "general"));
    }

    @Test
    void customerCannotWire() {
        assertThrows(UnauthorizedException.class, () ->
                service.wireTransfer(null, 10, 20, BigDecimal.TEN, "note", "general"));
        verifyNoInteractions(accountDao, noteService, logService);
    }

    // ---------- freeze / unfreeze ----------

    @Test
    void freezeSetsStatusAndAutoTags() {
        stub(acct(10, "500.00", "ACTIVE"));

        service.freeze(dana, 10, "Odd wires overnight", "suspicious activity");

        verify(accountDao).changeAccountStatus(10, "FROZEN");
        verify(noteService).addNote(eq(dana), eq(10), eq("Odd wires overnight"),
                contains("account-frozen"), isNull());
    }

    @Test
    void cannotFreezeAlreadyFrozenAccount() {
        stub(acct(10, "500.00", "FROZEN"));
        assertThrows(ValidationException.class, () -> service.freeze(dana, 10, "again", "general"));
        verify(accountDao, never()).changeAccountStatus(anyInt(), any());
    }

    @Test
    void cannotUnfreezeClosedAccount() {
        stub(acct(10, "0.00", "CLOSED"));
        assertThrows(ValidationException.class, () -> service.unfreeze(dana, 10, "review done", "resolved"));
    }

    @Test
    void unfreezeRequiresNote() {
        assertThrows(ValidationException.class, () -> service.unfreeze(dana, 10, "", "resolved"));
        verifyNoInteractions(accountDao);
    }

    // ---------- lookup ----------

    @Test
    void customerLookupIsLogged() {
        when(customerDao.findByEmail("ty@test.com"))
                .thenReturn(new Customer(3, "Ty", "P", "ty@test.com", "h", null));

        service.findCustomer(dana, "  TY@test.com ");

        verify(logService).record(dana, "VIEW_CUSTOMER", "CUSTOMER", 3, "Looked up ty@test.com");
    }

    @Test
    void unknownCustomerGivesClearError() {
        assertThrows(ValidationException.class, () -> service.findCustomer(dana, "nobody@test.com"));
    }

    // ---------- helpers ----------

    private Account acct(int number, String balance, String status) {
        return new Account(number, new BigDecimal(balance), status, "CHECKING", 3);
    }

    private void stub(Account a) {
        when(accountDao.findByAccountNumber(a.getAccountNumber())).thenReturn(a);
    }
}