package com.revature.bank.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class ConnectionFactory {

    private static final Properties props = new Properties();
    private static MongoClient mongoClient;

    // runs ONCE, the first time this class is used
    static {
        try (InputStream in = ConnectionFactory.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties not found. "
                        + "Copy application.properties.EXAMPLE to application.properties and fill in your values.");
            }
            props.load(in);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read application.properties.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"), props.getProperty("db.user"), props.getProperty("db.password"));
    }

    // one MongoClient for the whole app; gives up after 5 seconds if Mongo isn't running
    public static MongoDatabase getMongoDatabase() {
        if (mongoClient == null) {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(props.getProperty("mongo.uri")))
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(5, TimeUnit.SECONDS))
                    .build();
            mongoClient = MongoClients.create(settings);
        }
        return mongoClient.getDatabase(props.getProperty("mongo.database"));
    }

    public static void closeMongo() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
        }
    }
}
