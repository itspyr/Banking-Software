package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.TransactionDao;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Account;
import com.revature.bank.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock AccountDao accountDao;
    @Mock TransactionDao transactionDao;
    AccountService service;

    static final int OWNER = 1;
    static final int STRANGER = 2;

    @BeforeEach
    void setUp() {
        service = new AccountService(accountDao, transactionDao);
    }

    // ---------- open ----------

    @Test
    void openAccountAcceptsLowercaseType() {
        service.openAccount(OWNER, " savings ");
        ArgumentCaptor<Account> saved = ArgumentCaptor.forClass(Account.class);
        verify(accountDao).saveAccount(saved.capture());
        assertEquals("SAVINGS", saved.getValue().getAccountType());
    }

    @Test
    void openAccountRejectsBadType() {
        assertThrows(ValidationException.class, () -> service.openAccount(OWNER, "crypto"));
        verifyNoInteractions(accountDao);
    }

    // ---------- deposit ----------

    @Test
    void depositAddsAndRecordsTransaction() {
        stub(acct(10, "100.00", "ACTIVE", OWNER));

        Account result = service.deposit(OWNER, 10, new BigDecimal("25.50"));

        assertEquals(new BigDecimal("125.50"), result.getAccountBalance());
        verify(accountDao).applyTransaction(10, "DEPOSIT", new BigDecimal("25.50"), new BigDecimal("125.50"));
    }

    @Test
    void depositRejectsZeroAndNegative() {
        assertThrows(ValidationException.class, () -> service.deposit(OWNER, 10, BigDecimal.ZERO));
        assertThrows(ValidationException.class, () -> service.deposit(OWNER, 10, new BigDecimal("-5")));
        verifyNoInteractions(accountDao, transactionDao);
    }

    // ---------- withdraw ----------

    @Test
    void withdrawBlocksOverdraft() {
        stub(acct(10, "50.00", "ACTIVE", OWNER));
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.withdraw(OWNER, 10, new BigDecimal("50.01")));
        assertEquals("Insufficient funds.", e.getMessage());
        verify(accountDao, never()).applyTransaction(anyInt(), any(), any(), any());
    }

    @Test
    void withdrawExactBalanceIsAllowed() {
        stub(acct(10, "50.00", "ACTIVE", OWNER));
        assertEquals(0, service.withdraw(OWNER, 10, new BigDecimal("50.00"))
                .getAccountBalance().compareTo(BigDecimal.ZERO));
    }

    @Test
    void frozenAccountShowsContactBankMessage() {
        stub(acct(10, "500.00", "FROZEN", OWNER));
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.withdraw(OWNER, 10, BigDecimal.TEN));
        assertTrue(e.getMessage().contains("frozen"));
        verify(accountDao, never()).applyTransaction(anyInt(), any(), any(), any());
    }

    @Test
    void closedAccountCannotTakeDeposits() {
        stub(acct(10, "0.00", "CLOSED", OWNER));
        assertThrows(ValidationException.class, () -> service.deposit(OWNER, 10, BigDecimal.TEN));
    }

    // ---------- ownership ----------

    @Test
    void cannotTouchSomeoneElsesAccount() {
        stub(acct(10, "500.00", "ACTIVE", OWNER));
        assertThrows(ValidationException.class, () -> service.withdraw(STRANGER, 10, BigDecimal.TEN));
        assertThrows(ValidationException.class, () -> service.getHistory(STRANGER, 10));
        verify(accountDao, never()).applyTransaction(anyInt(), any(), any(), any());
        verifyNoInteractions(transactionDao);
    }

    // ---------- transfer ----------

    @Test
    void transferSendsBothNewBalances() {
        stub(acct(10, "100.00", "ACTIVE", OWNER));
        stub(acct(20, "5.00", "ACTIVE", STRANGER));

        service.transfer(OWNER, 10, 20, new BigDecimal("40.00"));

        verify(accountDao).transfer(10, 20, new BigDecimal("40.00"),
                new BigDecimal("60.00"), new BigDecimal("45.00"), null);
    }

    @Test
    void transferToSameAccountRejected() {
        assertThrows(ValidationException.class,
                () -> service.transfer(OWNER, 10, 10, BigDecimal.TEN));
    }

    @Test
    void transferToMissingAccountRejected() {
        stub(acct(10, "100.00", "ACTIVE", OWNER));
        when(accountDao.findByAccountNumber(99)).thenReturn(null);
        assertThrows(ValidationException.class,
                () -> service.transfer(OWNER, 10, 99, BigDecimal.TEN));
        verify(accountDao, never()).transfer(anyInt(), anyInt(), any(), any(), any(), any());
    }

    @Test
    void transferToFrozenAccountRejected() {
        stub(acct(10, "100.00", "ACTIVE", OWNER));
        stub(acct(20, "0.00", "FROZEN", STRANGER));
        assertThrows(ValidationException.class,
                () -> service.transfer(OWNER, 10, 20, BigDecimal.TEN));
    }
    @Test
    void historyFilterByTypeMatchesPrefix() {
        stub(acct(10, "100.00", "ACTIVE", OWNER));
        when(transactionDao.getTransactions(10)).thenReturn(List.of(
                tx("DEPOSIT"), tx("TRANSFER_OUT"), tx("TRANSFER_IN"), tx("WITHDRAWAL")));

        assertEquals(2, service.getHistory(OWNER, 10, "transfer", null, null).size());
    }

    @Test
    void historyRejectsBackwardsDates() {
        LocalDate today = LocalDate.now();
        assertThrows(ValidationException.class,
                () -> service.getHistory(OWNER, 10, null, today, today.minusDays(1)));
    }

    private Transaction tx(String type) {
        return new Transaction(1, 10, type, BigDecimal.ONE, BigDecimal.ONE, LocalDateTime.now(), null);
    }

    // ---------- close ----------

    @Test
    void cannotCloseAccountWithMoneyInIt() {
        stub(acct(10, "0.01", "ACTIVE", OWNER));
        assertThrows(ValidationException.class, () -> service.closeAccount(OWNER, 10));
        verify(accountDao, never()).changeAccountStatus(anyInt(), any());
    }

    @Test
    void cannotCloseFrozenAccount() {
        stub(acct(10, "0.00", "FROZEN", OWNER));
        assertThrows(ValidationException.class, () -> service.closeAccount(OWNER, 10));
        verify(accountDao, never()).changeAccountStatus(anyInt(), any());
    }

    @Test
    void withdrawRecordsWithdrawalType() {
        stub(acct(10, "80.00", "ACTIVE", OWNER));
        service.withdraw(OWNER, 10, new BigDecimal("30.00"));
        verify(accountDao).applyTransaction(10, "WITHDRAWAL", new BigDecimal("30.00"), new BigDecimal("50.00"));
    }

    @Test
    void closeEmptyAccountWorks() {
        stub(acct(10, "0.00", "ACTIVE", OWNER));
        service.closeAccount(OWNER, 10);
        verify(accountDao).changeAccountStatus(10, "CLOSED");
    }

    // ---------- helpers ----------

    private Account acct(int number, String balance, String status, int owner) {
        return new Account(number, new BigDecimal(balance), status, "CHECKING", owner);
    }

    private void stub(Account a) {
        when(accountDao.findByAccountNumber(a.getAccountNumber())).thenReturn(a);
    }
}