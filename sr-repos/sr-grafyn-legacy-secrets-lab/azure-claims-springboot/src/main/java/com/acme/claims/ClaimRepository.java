package com.acme.claims;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClaimRepository {
    private final JdbcTemplate jdbc;

    public ClaimRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> openClaims() {
        return jdbc.queryForList("SELECT id, member_id, amount FROM claims WHERE status = 'OPEN'");
    }
}
