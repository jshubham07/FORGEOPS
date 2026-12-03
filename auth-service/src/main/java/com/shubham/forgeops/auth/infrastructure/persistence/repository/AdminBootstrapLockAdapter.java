package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.application.port.out.AdminBootstrapLockPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminBootstrapLockAdapter implements AdminBootstrapLockPort
{

    private final JdbcTemplate jdbcTemplate;

    public AdminBootstrapLockAdapter(JdbcTemplate jdbcTemplate)
    {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void acquireExclusiveLock()
    {
        jdbcTemplate.query("select pg_advisory_xact_lock(728104318)", resultSet -> null);
    }

}
