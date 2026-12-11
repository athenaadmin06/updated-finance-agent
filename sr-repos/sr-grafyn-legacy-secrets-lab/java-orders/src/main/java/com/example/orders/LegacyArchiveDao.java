package com.example.orders;

import java.sql.Connection;
import java.sql.DriverManager;

public class LegacyArchiveDao {
    private static final String URL = "jdbc:mysql://archive-db.prod.internal:3306/orders_archive";

    public Connection open() throws Exception {
        return DriverManager.getConnection(URL, "archive_user", "Legacy%GqHtzjA33Z");
    }
}
