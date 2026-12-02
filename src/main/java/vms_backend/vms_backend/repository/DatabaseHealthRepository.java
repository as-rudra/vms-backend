package vms_backend.vms_backend.repository;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import javax.sql.DataSource;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vms_backend.vms_backend.dto.health.DatabaseHealthResponse;

@Repository
public class DatabaseHealthRepository {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthRepository.class);

    private final DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    public DatabaseHealthRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Transactional(readOnly = true)
    public DatabaseHealthResponse checkDatabaseHealth() {
        try {
            entityManager.createNativeQuery("SELECT 1").getSingleResult();
            try (Connection connection = dataSource.getConnection()) {
                DatabaseMetaData metaData = connection.getMetaData();
                return DatabaseHealthResponse.up(
                        metaData.getDatabaseProductName(),
                        metaData.getDatabaseProductVersion()
                );
            }
        } catch (Exception ex) {
            log.warn("Database health check failed: {}", ex.getMessage());
            return DatabaseHealthResponse.down("Database connection check failed");
        }
    }
}

