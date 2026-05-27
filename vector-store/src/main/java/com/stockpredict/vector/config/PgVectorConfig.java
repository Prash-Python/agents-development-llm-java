package com.stockpredict.vector.config;

import com.pgvector.PGvector;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Registers the {@code vector} type with the PostgreSQL JDBC driver so that
 * {@link com.pgvector.PGvector} round-trips work correctly.
 */
@Configuration
@ConditionalOnClass(PGvector.class)
public class PgVectorConfig {

    @Autowired
    private DataSource dataSource;

    @PostConstruct
    public void registerPgVectorType() throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            PGvector.addVectorType(conn);
        }
    }
}
