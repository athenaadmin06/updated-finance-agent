package com.example.orders;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class ReportingClient {
    public Connection connect() throws Exception {
        Properties p = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/db.properties")) {
            p.load(in);
        }
        return DriverManager.getConnection(
            p.getProperty("reporting.jdbc.url"),
            p.getProperty("reporting.jdbc.user"),
            p.getProperty("reporting.jdbc.password"));
    }
}
