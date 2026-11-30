package com.revature.bank.service;

import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock AccountNoteDao noteDao;
    @Mock ActivityLogDao logDao;

    NoteService service;
    Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com", "hash");

    @BeforeEach
    void setUp() {
        service = new NoteService(noteDao, logDao);
    }

    @Test
    void addNoteSavesNormalizedTagsAndLogsIt() {
        when(noteDao.create(any())).thenAnswer(inv -> inv.getArgument(0));

        AccountNote note = service.addNote(dana, 5, "  Customer asked for a wire  ",
                "Wire Transfer, customer request, wire transfer", null);

        assertEquals(List.of("wire-transfer", "customer-request"), note.getTags());
        assertEquals("Customer asked for a wire", note.getText());

        ArgumentCaptor<ActivityLog> logged = ArgumentCaptor.forClass(ActivityLog.class);
        verify(logDao).create(logged.capture());
        assertEquals("CREATE_NOTE", logged.getValue().getActionType());
        assertEquals(5, logged.getValue().getTargetId());
    }

    @Test
    void nonEmployeeCannotAddNote() {
        assertThrows(UnauthorizedException.class,
                () -> service.addNote(null, 5, "hi", "general", null));
        verifyNoInteractions(noteDao, logDao);
    }

    @Test
    void blankTextIsRejected() {
        assertThrows(ValidationException.class,
                () -> service.addNote(dana, 5, "   ", "general", null));
        verifyNoInteractions(noteDao);
    }

    @Test
    void blankTagsAreRejected() {
        assertThrows(ValidationException.class,
                () -> service.addNote(dana, 5, "Real text", " , ,", null));
        verifyNoInteractions(noteDao);
    }
}