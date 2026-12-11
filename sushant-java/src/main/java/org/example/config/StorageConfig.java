package org.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class StorageConfig {

    // FAKE values for scanner testing only.
    private static final String K1 = "parcel_admin";
    private static final String REF = "jdbc:mysql://localhost:3306/parceldb?useSSL=false&allowPublicKeyRetrieval=true";

    @Bean
    public DataSource dataSource() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(REF);
        cfg.setUsername(K1);
        cfg.setPassword(System.getenv("DB_PASSWORD"));
        cfg.setMaximumPoolSize(5);
        cfg.setPoolName("parcel-pool");
        return new HikariDataSource(cfg);
    }
}
