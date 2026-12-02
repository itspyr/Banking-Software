package com.revature.bank.dao;

import com.revature.bank.model.AccountNote;

import java.time.LocalDateTime;
import java.util.List;

public interface AccountNoteDao {

    AccountNote create(AccountNote note);

    // newest first
    List<AccountNote> findByAccountId(int accountId);

    // matchAll = true  -> note has ALL the tags ($all)
    // matchAll = false -> note has ANY of the tags ($in)
    List<AccountNote> findByAccountIdAndTags(int accountId, List<String> tags, boolean matchAll);

    // same, across every account
    List<AccountNote> findByTags(List<String> tags, boolean matchAll);

    // every tag used so far, for "existing tags" suggestions
    List<String> findDistinctTags();

    // US-31: any argument can be null = "don't filter on this"; newest first
    List<AccountNote> findByFilter(Integer accountId, Integer employeeId,
                                   LocalDateTime from, LocalDateTime to);
}