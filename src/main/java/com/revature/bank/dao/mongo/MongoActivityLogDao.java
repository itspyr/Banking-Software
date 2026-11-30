package com.revature.bank.dao.mongo;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import com.revature.bank.dao.ActivityLogDao;
import com.revature.bank.model.ActivityLog;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MongoActivityLogDao implements ActivityLogDao {

    private final MongoCollection<Document> logs;

    public MongoActivityLogDao(MongoDatabase db) {
        this.logs = db.getCollection("activity_logs");
        logs.createIndex(Indexes.compoundIndex(
                Indexes.ascending("targetType", "targetId"), Indexes.descending("createdAt")));
        logs.createIndex(Indexes.compoundIndex(
                Indexes.ascending("employeeId"), Indexes.descending("createdAt")));
    }

    @Override
    public ActivityLog create(ActivityLog log) {
        Document doc = new Document("employeeId", log.getEmployeeId())
                .append("actionType", log.getActionType())
                .append("targetType", log.getTargetType())
                .append("targetId", log.getTargetId())
                .append("details", log.getDetails())
                .append("createdAt", toDate(log.getCreatedAt()));
        logs.insertOne(doc);
        log.setLogId(doc.getObjectId("_id").toHexString());
        return log;
    }

    @Override
    public List<ActivityLog> findByTarget(String targetType, int targetId) {
        return toList(logs.find(Filters.and(
                        Filters.eq("targetType", targetType),
                        Filters.eq("targetId", targetId)))
                .sort(Sorts.descending("createdAt")));
    }

    @Override
    public List<ActivityLog> findByFilter(Integer employeeId, String actionType,
                                          LocalDateTime from, LocalDateTime to) {
        List<Bson> filters = new ArrayList<>();
        if (employeeId != null) filters.add(Filters.eq("employeeId", employeeId));
        if (actionType != null) filters.add(Filters.eq("actionType", actionType));
        if (from != null) filters.add(Filters.gte("createdAt", toDate(from)));
        if (to != null) filters.add(Filters.lte("createdAt", toDate(to)));

        Bson query = filters.isEmpty() ? new Document() : Filters.and(filters);
        return toList(logs.find(query).sort(Sorts.descending("createdAt")));
    }

    // ---- mapping ----

    private ActivityLog fromDocument(Document d) {
        return new ActivityLog(
                d.getObjectId("_id").toHexString(),
                d.getInteger("employeeId"),
                d.getString("actionType"),
                d.getString("targetType"),
                d.getInteger("targetId"),
                d.getString("details"),
                toLocal(d.getDate("createdAt")));
    }

    private List<ActivityLog> toList(FindIterable<Document> docs) {
        List<ActivityLog> result = new ArrayList<>();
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