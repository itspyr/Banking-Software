package com.revature.bank.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionFactory {

    private static final Properties props = new Properties();

    // static block = runs ONCE, the first time this class is used
    static {
        try (InputStream in = ConnectionFactory.class.getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (in == null) { // if IN is null then throw runtimeexception
                throw new RuntimeException("application.properties not found. Copy application.properties.EXAMPLE and fill in your values.");
            }
            props.load(in); // load the file into props


        } catch (Exception e) {
            throw new RuntimeException("Could not load application.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        // pulls user, url, and pass from props
        return DriverManager.getConnection(props.getProperty("db.url"), props.getProperty("db.user"), props.getProperty("db.password"));
    }
}