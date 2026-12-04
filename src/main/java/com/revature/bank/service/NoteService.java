package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class NoteService {

    private final AccountNoteDao noteDao;
    private final ActivityLogDao logDao;
    private final AccountDao accountDao;

    public NoteService(AccountNoteDao noteDao, ActivityLogDao logDao, AccountDao accountDao) {
        this.noteDao = noteDao;
        this.logDao = logDao;
        this.accountDao = accountDao;
    }

    public AccountNote addNote(Employee employee, int accountId, String text,
                               String tagsInput, Integer relatedTransactionId) {
        requireEmployee(employee);
        if (text == null || text.isBlank()) {
            throw new ValidationException("Note text cannot be empty.");
        }
        List<String> tags = TagNormalizer.parse(tagsInput);
        if (accountDao.findByAccountNumber(accountId) == null) {
            throw new ValidationException("Account #" + accountId + " not found.");
        }

        AccountNote note = noteDao.create(new AccountNote(
                accountId, employee.getEmployeeId(), text.trim(), tags, relatedTransactionId));

        try {
            logDao.create(new ActivityLog(employee.getEmployeeId(), "CREATE_NOTE",
                    "ACCOUNT", accountId, "Tags: " + tags));
        } catch (RuntimeException ignored) {
            // note is saved; a missing log line shouldn't make the note look failed
        }
        return note;
    }

    // US-30: all notes on an account, newest first
    public List<AccountNote> getNotes(Employee employee, int accountId) {
        requireEmployee(employee);
        return noteDao.findByAccountId(accountId);
    }

    // US-34: search by tags; accountId null = across all accounts
    public List<AccountNote> searchByTags(Employee employee, Integer accountId,
                                          String tagsInput, boolean matchAll) {
        requireEmployee(employee);
        List<String> tags = TagNormalizer.parse(tagsInput);
        return accountId == null
                ? noteDao.findByTags(tags, matchAll)
                : noteDao.findByAccountIdAndTags(accountId, tags, matchAll);
    }

    // US-31: filter by author and/or date range (accountId null = all accounts)
    public List<AccountNote> filterNotes(Employee employee, Integer accountId, Integer authorId,
                                         LocalDateTime from, LocalDateTime to) {
        requireEmployee(employee);
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("Start date must be before end date.");
        }
        return noteDao.findByFilter(accountId, authorId, from, to);
    }

    // US-35: suggested tags + tags already in use, sorted, no repeats
    public List<String> getTagSuggestions(Employee employee) {
        requireEmployee(employee);
        Set<String> all = new TreeSet<>(TagNormalizer.SUGGESTED_TAGS);
        all.addAll(noteDao.findDistinctTags());
        return new ArrayList<>(all);
    }

    // US-37: accounts whose newest suspicious/resolved note is still suspicious
    public List<Integer> getOpenSuspiciousAccounts(Employee employee) {
        requireEmployee(employee);
        List<AccountNote> notes = noteDao.findByTags(List.of("suspicious-activity", "resolved"), false);

        Set<Integer> seen = new HashSet<>();
        List<Integer> open = new ArrayList<>();
        for (AccountNote n : notes) {               // newest first
            if (seen.add(n.getAccountId())) {       // first time = newest note for that account
                if (!n.getTags().contains("resolved")) {
                    open.add(n.getAccountId());
                }
            }
        }
        return open;
    }

    private void requireEmployee(Employee employee) {
        if (employee == null) {
            throw new UnauthorizedException("Only employees can access notes.");
        }
    }
}