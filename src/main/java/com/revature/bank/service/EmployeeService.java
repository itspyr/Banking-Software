package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.CustomerDao;
import com.revature.bank.dao.TransactionDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Account;
import com.revature.bank.model.Customer;
import com.revature.bank.model.Employee;
import com.revature.bank.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public class EmployeeService {

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final TransactionDao transactionDao;
    private final NoteService noteService;
    private final ActivityLogService logService;

    public EmployeeService(CustomerDao customerDao, AccountDao accountDao, TransactionDao transactionDao,
                           NoteService noteService, ActivityLogService logService) {
        this.customerDao = customerDao;
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
        this.noteService = noteService;
        this.logService = logService;
    }

    // ---------- US-20: lookup ----------

    public Customer findCustomer(Employee e, String email) {
        requireEmployee(e);
        if (email == null || email.isBlank()) {
            throw new ValidationException("Enter an email.");
        }
        Customer c = customerDao.findByEmail(email.trim().toLowerCase());
        if (c == null) {
            throw new ValidationException("No customer with that email.");
        }
        logService.record(e, "VIEW_CUSTOMER", "CUSTOMER", c.getCustomerId(), "Looked up " + c.getEmail());
        return c;
    }

    public List<Account> getCustomerAccounts(Employee e, int customerId) {
        requireEmployee(e);
        return accountDao.viewAccounts(customerId);
    }

    public List<Transaction> getAccountHistory(Employee e, int accountNumber) {
        requireEmployee(e);
        requireAccount(accountNumber);
        logService.record(e, "VIEW_ACCOUNT", "ACCOUNT", accountNumber, "Viewed transaction history");
        return transactionDao.getTransactions(accountNumber);
    }

    // ---------- US-22/23: wire transfer, note required ----------

    public ActionResult wireTransfer(Employee e, int fromNumber, int toNumber, BigDecimal amount,
                                     String noteText, String tags) {
        requireEmployee(e);
        requireNote(noteText, tags);
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("Amount must be more than 0.");
        }
        if (fromNumber == toNumber) {
            throw new ValidationException("Can't wire to the same account.");
        }
        Account from = requireAccount(fromNumber);
        Account to = requireAccount(toNumber);
        requireActive(from);
        requireActive(to);
        if (from.getAccountBalance().compareTo(amount) < 0) {
            throw new ValidationException("Insufficient funds.");
        }

        accountDao.transfer(fromNumber, toNumber, amount,
                from.getAccountBalance().subtract(amount), to.getAccountBalance().add(amount),
                e.getEmployeeId());

        String details = "Wired $" + amount + " from #" + fromNumber + " to #" + toNumber;
        return afterCommit(e, fromNumber, "WIRE_TRANSFER", details, noteText, tags + ",wire-transfer");
    }

    // ---------- US-24/25: freeze / unfreeze, note required ----------

    public ActionResult freeze(Employee e, int accountNumber, String noteText, String tags) {
        return changeStatus(e, accountNumber, "FROZEN", "FREEZE_ACCOUNT", noteText, tags + ",account-frozen");
    }

    public ActionResult unfreeze(Employee e, int accountNumber, String noteText, String tags) {
        return changeStatus(e, accountNumber, "ACTIVE", "UNFREEZE_ACCOUNT", noteText, tags + ",account-unfrozen");
    }

    private ActionResult changeStatus(Employee e, int accountNumber, String newStatus, String action,
                                      String noteText, String tags) {
        requireEmployee(e);
        requireNote(noteText, tags);
        Account acc = requireAccount(accountNumber);
        if (acc.getStatus().equals("CLOSED")) {
            throw new ValidationException("Closed accounts can't be frozen or unfrozen.");
        }
        if (acc.getStatus().equals(newStatus)) {
            throw new ValidationException("Account is already " + newStatus.toLowerCase() + ".");
        }
        accountDao.changeAccountStatus(accountNumber, newStatus);
        return afterCommit(e, accountNumber, action, "Status set to " + newStatus, noteText, tags);
    }

    // ---------- US-46: Postgres already committed; Mongo problems are reported, never undo it ----------

    private ActionResult afterCommit(Employee e, int accountNumber, String action, String details,
                                     String noteText, String tags) {
        boolean logSaved = logService.record(e, action, "ACCOUNT", accountNumber, details);
        boolean noteSaved;
        try {
            noteService.addNote(e, accountNumber, noteText, tags, null);
            noteSaved = true;
        } catch (RuntimeException ex) {
            noteSaved = false;
        }
        return new ActionResult(details, noteSaved, logSaved);
    }

    // ---------- rules ----------

    private void requireEmployee(Employee e) {
        if (e == null) {
            throw new UnauthorizedException("Only employees can do this.");
        }
    }

    private void requireNote(String noteText, String tags) {
        if (noteText == null || noteText.isBlank()) {
            throw new ValidationException("A note is required for this action.");
        }
        TagNormalizer.parse(tags + ",general");
    }

    private Account requireAccount(int accountNumber) {
        Account acc = accountDao.findByAccountNumber(accountNumber);
        if (acc == null) {
            throw new ValidationException("Account #" + accountNumber + " not found.");
        }
        return acc;
    }

    private void requireActive(Account acc) {
        if (!acc.getStatus().equals("ACTIVE")) {
            throw new ValidationException("Account #" + acc.getAccountNumber() + " is "
                    + acc.getStatus().toLowerCase() + ".");
        }
    }
}