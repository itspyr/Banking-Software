package com.revature.bank.service;

import com.revature.bank.dao.AccountDao;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.exception.UnauthorizedException;
import com.revature.bank.exception.ValidationException;
import com.revature.bank.model.Account;
import com.revature.bank.model.AccountNote;
import com.revature.bank.model.ActivityLog;
import com.revature.bank.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock AccountNoteDao noteDao;
    @Mock ActivityLogDao logDao;
    @Mock AccountDao accountDao;

    NoteService service;
    Employee dana = new Employee(1, "Dana", "Reyes", "dana.reyes@bank.com", "hash");

    @BeforeEach
    void setUp() {
        service = new NoteService(noteDao, logDao, accountDao);
    }

    @Test
    void addNoteSavesNormalizedTagsAndLogsIt() {
        when(accountDao.findByAccountNumber(5))
                .thenReturn(new Account(5, BigDecimal.ZERO, "ACTIVE", "CHECKING", 1));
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
    void cannotAddNoteToMissingAccount() {
        when(accountDao.findByAccountNumber(99)).thenReturn(null);
        assertThrows(ValidationException.class,
                () -> service.addNote(dana, 99, "text", "general", null));
        verifyNoInteractions(noteDao);
    }

    @Test
    void nonEmployeeCannotAddNote() {
        assertThrows(UnauthorizedException.class,
                () -> service.addNote(null, 5, "hi", "general", null));
        verifyNoInteractions(noteDao, logDao, accountDao);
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

    @Test
    void customerCannotViewNotes() {
        assertThrows(UnauthorizedException.class, () -> service.getNotes(null, 5));
        verifyNoInteractions(noteDao);
    }

    @Test
    void searchOnOneAccountUsesNormalizedTags() {
        service.searchByTags(dana, 5, "Fraud Review", true);
        verify(noteDao).findByAccountIdAndTags(5, List.of("fraud-review"), true);
    }

    @Test
    void searchAcrossAllAccountsWhenNoAccountGiven() {
        service.searchByTags(dana, null, "suspicious activity, fraud review", false);
        verify(noteDao).findByTags(List.of("suspicious-activity", "fraud-review"), false);
    }

    @Test
    void tagSuggestionsMergeStarterAndExistingTags() {
        when(noteDao.findDistinctTags()).thenReturn(List.of("vip-customer", "general"));

        List<String> tags = service.getTagSuggestions(dana);

        assertTrue(tags.contains("vip-customer"));
        assertTrue(tags.contains("fraud-review"));
        assertEquals(1, tags.stream().filter("general"::equals).count());
    }

    @Test
    void openSuspiciousAccountsIgnoresResolvedOnes() {
        when(noteDao.findByTags(any(), eq(false))).thenReturn(List.of(
                note(7, "resolved"),
                note(5, "suspicious-activity"),
                note(7, "suspicious-activity")));

        assertEquals(List.of(5), service.getOpenSuspiciousAccounts(dana));
    }

    @Test
    void filterPassesAuthorAndDatesToDao() {
        LocalDateTime from = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 12, 2, 23, 59, 59);
        service.filterNotes(dana, 5, 2, from, to);
        verify(noteDao).findByFilter(5, 2, from, to);
    }

    @Test
    void filterRejectsBackwardsDates() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(ValidationException.class,
                () -> service.filterNotes(dana, null, null, now, now.minusDays(1)));
        verifyNoInteractions(noteDao);
    }

    @Test
    void customerCannotFilterNotes() {
        assertThrows(UnauthorizedException.class,
                () -> service.filterNotes(null, null, null, null, null));
        verifyNoInteractions(noteDao);
    }

    private AccountNote note(int accountId, String tag) {
        return new AccountNote(accountId, 1, "text", List.of(tag), null);
    }
}