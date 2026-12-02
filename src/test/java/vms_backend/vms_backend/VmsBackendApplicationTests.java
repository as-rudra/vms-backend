package vms_backend.vms_backend;

import javax.sql.DataSource;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vms_backend.vms_backend.dto.health.DatabaseHealthResponse;
import vms_backend.vms_backend.entity.Vehicle;
import vms_backend.vms_backend.repository.DatabaseHealthRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class VmsBackendApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private DatabaseHealthRepository databaseHealthRepository;

    @Test
    void contextLoadsWithJpaAndDatabaseConnectivity() {
        assertThat(dataSource).isNotNull();
        assertThat(entityManagerFactory).isNotNull();
        assertThat(entityManagerFactory.getMetamodel().entity(Vehicle.class)).isNotNull();

        DatabaseHealthResponse health = databaseHealthRepository.checkDatabaseHealth();
        assertThat(health.status()).isEqualTo("UP");
        assertThat(health.product()).isNotBlank();
    }
}
