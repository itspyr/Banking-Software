package com.revature.bank.service;

import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityLogServiceTest {

    @Mock ActivityLogDao logDao;
    ActivityLogService service;
    Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com", "hash");

    @BeforeEach
    void setUp() {
        service = new ActivityLogService(logDao);
    }

    @Test
    void accountLogLooksUpAccountTarget() {
        service.getAccountLog(dana, 5);
        verify(logDao).findByTarget("ACCOUNT", 5);
    }

    @Test
    void customerCannotViewLogs() {
        assertThrows(UnauthorizedException.class, () -> service.getAccountLog(null, 5));
        verifyNoInteractions(logDao);
    }

    @Test
    void actionTypeIsCleanedUpBeforeSearch() {
        service.filterLogs(dana, null, " wire transfer ", null, null);
        verify(logDao).findByFilter(null, "WIRE_TRANSFER", null, null);
    }

    @Test
    void blankActionTypeMeansNoFilter() {
        service.filterLogs(dana, 2, "  ", null, null);
        verify(logDao).findByFilter(2, null, null, null);
    }

    @Test
    void startAfterEndIsRejected() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(ValidationException.class,
                () -> service.filterLogs(dana, null, null, now, now.minusDays(1)));
        verifyNoInteractions(logDao);
    }

    @Test
    void recordReturnsFalseWhenMongoFails() {
        when(logDao.create(any())).thenThrow(new RuntimeException("Mongo down"));
        assertFalse(service.record(dana, "WIRE_TRANSFER", "ACCOUNT", 5, "test"));
    }

    @Test
    void recordReturnsTrueWhenSaved() {
        assertTrue(service.record(dana, "WIRE_TRANSFER", "ACCOUNT", 5, "test"));
    }
}