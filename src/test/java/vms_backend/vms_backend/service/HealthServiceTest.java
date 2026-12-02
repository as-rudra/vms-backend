package vms_backend.vms_backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import vms_backend.vms_backend.controller.HealthController;
import vms_backend.vms_backend.dto.health.DatabaseHealthResponse;
import vms_backend.vms_backend.dto.health.HealthResponse;
import vms_backend.vms_backend.repository.DatabaseHealthRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HealthServiceTest {

    @Mock
    private DatabaseHealthRepository databaseHealthRepository;

    private HealthController healthController;

    @BeforeEach
    void setUp() {
        HealthService healthService = new HealthService(databaseHealthRepository, "vms-backend");
        healthController = new HealthController(healthService);
    }

    @Test
    void returnsOkWhenDatabaseIsUp() {
        when(databaseHealthRepository.checkDatabaseHealth())
                .thenReturn(DatabaseHealthResponse.up("MySQL", "8.0"));

        ResponseEntity<HealthResponse> response = healthController.health();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo("UP");
        assertThat(response.getBody().database().product()).isEqualTo("MySQL");
    }

    @Test
    void returnsServiceUnavailableWhenDatabaseIsDown() {
        when(databaseHealthRepository.checkDatabaseHealth())
                .thenReturn(DatabaseHealthResponse.down("Database connection check failed"));

        ResponseEntity<HealthResponse> response = healthController.health();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo("DOWN");
        assertThat(response.getBody().database().status()).isEqualTo("DOWN");
    }
}

