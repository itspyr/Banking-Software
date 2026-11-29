package com.revature.bank.model;
import java.time.LocalDateTime;
import java.util.List;


public class AccountNote {
    private String noteId;
    private int accountId;
    private int employeeId;
    private String text;
    private List<String> tags;
    private LocalDateTime createdAt;
    private Integer relatedTransactionId;

    public AccountNote(String noteId, int accountId, int employeeId, String text,
                       List<String> tags, LocalDateTime createdAt, Integer relatedTransactionId) {
        this.noteId = noteId;
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.text = text;
        this.tags = tags;
        this.createdAt = createdAt;
        this.relatedTransactionId = relatedTransactionId;
    }

    public AccountNote(int accountId, int employeeId, String text, List<String> tags, Integer relatedTransactionId) {
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.text = text;
        this.tags = tags;
        this.relatedTransactionId = relatedTransactionId;
        this.createdAt = LocalDateTime.now();
    }


    public String getNoteId() {
        return noteId;
    }

    public void setNoteId(String noteId) {
        this.noteId = noteId;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getText() {
        return text;
    }


    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getRelatedTransactionId() {
        return relatedTransactionId;
    }

    public void setRelatedTransactionId(Integer relatedTransactionId) {
        this.relatedTransactionId = relatedTransactionId;
    }
    @Override
    public String toString() {
        return "[" + createdAt + "] Employee #" + employeeId + " | Tags: " + tags + " | " + text;
    }

}
