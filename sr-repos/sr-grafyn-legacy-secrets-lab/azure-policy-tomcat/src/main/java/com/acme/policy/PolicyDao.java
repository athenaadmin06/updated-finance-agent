package com.acme.policy;

import java.sql.Connection;
import javax.naming.InitialContext;
import javax.sql.DataSource;

public class PolicyDao {
    public Connection open() throws Exception {
        DataSource ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/PolicyDB");
        return ds.getConnection();
    }
}
