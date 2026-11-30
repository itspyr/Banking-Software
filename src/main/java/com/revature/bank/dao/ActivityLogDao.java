package com.revature.bank.dao;

import com.revature.bank.model.ActivityLog;

import java.time.LocalDateTime;
import java.util.List;

public interface ActivityLogDao {

    ActivityLog create(ActivityLog log);

    // newest first, e.g. ("ACCOUNT", 5) = everything done to account 5
    List<ActivityLog> findByTarget(String targetType, int targetId);

    // any argument can be null = "don't filter on this"
    List<ActivityLog> findByFilter(Integer employeeId, String actionType,
                                   LocalDateTime from, LocalDateTime to);
}