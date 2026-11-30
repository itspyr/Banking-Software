package com.revature.bank.service;

import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;

import java.util.List;

public class NoteService {

    private final AccountNoteDao noteDao;
    private final ActivityLogDao logDao;

    public NoteService(AccountNoteDao noteDao, ActivityLogDao logDao) {
        this.noteDao = noteDao;
        this.logDao = logDao;
    }

    public AccountNote addNote(Employee employee, int accountId, String text,
                               String tagsInput, Integer relatedTransactionId) {
        if (employee == null) {
            throw new UnauthorizedException("Only employees can add notes.");
        }
        if (text == null || text.isBlank()) {
            throw new ValidationException("Note text cannot be empty.");
        }
        List<String> tags = TagNormalizer.parse(tagsInput);

        AccountNote note = noteDao.create(new AccountNote(
                accountId, employee.getEmployeeId(), text.trim(), tags, relatedTransactionId));

        logDao.create(new ActivityLog(employee.getEmployeeId(), "CREATE_NOTE",
                "ACCOUNT", accountId, "Tags: " + tags));
        return note;
    }

}