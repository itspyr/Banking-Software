package com.revature.bank.service;

import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;

import java.time.LocalDateTime;
import java.util.List;

public class ActivityLogService {

    private final ActivityLogDao logDao;

    public ActivityLogService(ActivityLogDao logDao) {
        this.logDao = logDao;
    }

    // US-41: everything employees did to one account
    public List<ActivityLog> getAccountLog(Employee employee, int accountId) {
        requireEmployee(employee);
        return logDao.findByTarget("ACCOUNT", accountId);
    }

    // US-42: any filter can be null/blank = ignored
    public List<ActivityLog> filterLogs(Employee employee, Integer employeeId, String actionType,
                                        LocalDateTime from, LocalDateTime to) {
        requireEmployee(employee);
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("Start date must be before end date.");
        }
        String action = (actionType == null || actionType.isBlank())
                ? null
                : actionType.trim().toUpperCase().replace(' ', '_');
        return logDao.findByFilter(employeeId, action, from, to);
    }

    // Other services call this. Returns false instead of throwing if Mongo fails,
    // so a logging problem never undoes the real action.
    public boolean record(Employee employee, String actionType, String targetType,
                          int targetId, String details) {
        try {
            logDao.create(new ActivityLog(employee.getEmployeeId(), actionType,
                    targetType, targetId, details));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private void requireEmployee(Employee employee) {
        if (employee == null) {
            throw new UnauthorizedException("Only employees can view activity logs.");
        }
    }
}