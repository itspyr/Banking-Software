package com.revature.bank.dao;

import com.revature.bank.model.AccountNote;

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
}