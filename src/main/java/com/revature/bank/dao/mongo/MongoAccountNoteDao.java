package com.revature.bank.dao.mongo;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import com.revature.bank.dao.AccountNoteDao;
import com.revature.bank.model.AccountNote;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MongoAccountNoteDao implements AccountNoteDao {

    private final MongoCollection<Document> notes;

    public MongoAccountNoteDao(MongoDatabase db) {
        this.notes = db.getCollection("account_notes");
        notes.createIndex(Indexes.compoundIndex(Indexes.ascending("accountId"), Indexes.descending("createdAt")));
        notes.createIndex(Indexes.ascending("tags"));
        notes.createIndex(Indexes.compoundIndex(Indexes.ascending("employeeId"), Indexes.descending("createdAt")));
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
        return toList(notes.find(Filters.and(
                        Filters.eq("accountId", accountId),
                        tagFilter(tags, matchAll)))
                .sort(Sorts.descending("createdAt")));
    }

    @Override
    public List<AccountNote> findByTags(List<String> tags, boolean matchAll) {
        return toList(notes.find(tagFilter(tags, matchAll))
                .sort(Sorts.descending("createdAt")));
    }

    @Override
    public List<String> findDistinctTags() {
        List<String> result = new ArrayList<>();
        notes.distinct("tags", String.class).into(result);
        result.sort(null);
        return result;
    }

    @Override
    public List<AccountNote> findByFilter(Integer accountId, Integer employeeId,
                                          LocalDateTime from, LocalDateTime to) {
        List<Bson> filters = new ArrayList<>();
        if (accountId != null) filters.add(Filters.eq("accountId", accountId));
        if (employeeId != null) filters.add(Filters.eq("employeeId", employeeId));
        if (from != null) filters.add(Filters.gte("createdAt", toDate(from)));
        if (to != null) filters.add(Filters.lte("createdAt", toDate(to)));

        Bson query = filters.isEmpty() ? new Document() : Filters.and(filters);
        return toList(notes.find(query).sort(Sorts.descending("createdAt")));
    }

    private Bson tagFilter(List<String> tags, boolean matchAll) {
        return matchAll ? Filters.all("tags", tags) : Filters.in("tags", tags);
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