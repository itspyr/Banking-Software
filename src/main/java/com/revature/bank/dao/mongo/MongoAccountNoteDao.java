package com.revature.bank.dao.mongo;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.model.AccountNote;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MongoAccountNoteDao implements AccountNoteDao {

    private final MongoCollection<Document> notes;

    public MongoAccountNoteDao(MongoDatabase db) {
        this.notes = db.getCollection("account_notes");
    }

    @Override
    public AccountNote create(AccountNote note) {
        Document doc = toDocument(note);
        notes.insertOne(doc);
        note.setNoteId(doc.getObjectId("_id").toHexString());
        return note;
    }

    @Override
    public List<AccountNote> findByAccountId(int accountId) {
        return toList(notes.find(Filters.eq("accountId", accountId))
                .sort(Sorts.descending("createdAt")));
    }

    @Override
    public List<AccountNote> findByAccountIdAndTags(int accountId, List<String> tags, boolean matchAll) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<AccountNote> findByTags(List<String> tags, boolean matchAll) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<String> findDistinctTags() {
        throw new UnsupportedOperationException("TODO");
    }

    // ---- mapping between Java objects and Mongo documents ----

    private Document toDocument(AccountNote n) {
        Document doc = new Document("accountId", n.getAccountId())
                .append("employeeId", n.getEmployeeId())
                .append("text", n.getText())
                .append("tags", n.getTags())
                .append("createdAt", toDate(n.getCreatedAt()));
        if (n.getRelatedTransactionId() != null) {
            doc.append("relatedTransactionId", n.getRelatedTransactionId());
        }
        return doc;
    }

    private AccountNote fromDocument(Document d) {
        return new AccountNote(
                d.getObjectId("_id").toHexString(),
                d.getInteger("accountId"),
                d.getInteger("employeeId"),
                d.getString("text"),
                d.getList("tags", String.class),
                toLocal(d.getDate("createdAt")),
                d.getInteger("relatedTransactionId"));
    }

    private List<AccountNote> toList(FindIterable<Document> docs) {
        List<AccountNote> result = new ArrayList<>();
        for (Document d : docs) {
            result.add(fromDocument(d));
        }
        return result;
    }

    private static Date toDate(LocalDateTime t) {
        return Date.from(t.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime toLocal(Date d) {
        return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault());
    }
}