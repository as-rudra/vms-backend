package vms_backend.vms_backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class VehicleControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void createListReadUpdateAndDeleteVehicleLifecycle() throws Exception {
        Long vehicleId = createVehicle(" dha-1001 ", "Acme Logistics", "Truck", "Toyota", "Hilux", "ACTIVE");

        // Read by ID
        mockMvc.perform(get("/api/v1/vehicles/{id}", vehicleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(vehicleId.intValue())))
                .andExpect(jsonPath("$.vehicleNumber", is("DHA-1001")))
                .andExpect(jsonPath("$.company", is("Acme Logistics")))
                .andExpect(jsonPath("$.type", is("Truck")))
                .andExpect(jsonPath("$.brand", is("Toyota")))
                .andExpect(jsonPath("$.model", is("Hilux")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));

        // Read by vehicleNumber (case-insensitive)
        mockMvc.perform(get("/api/v1/vehicles/by-number/{vehicleNumber}", "dha-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(vehicleId.intValue())))
                .andExpect(jsonPath("$.vehicleNumber", is("DHA-1001")));

        // List paginated
        mockMvc.perform(get("/api/v1/vehicles").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.content[0].vehicleNumber", is("DHA-1001")));

        // Update keeping own vehicleNumber
        mockMvc.perform(put("/api/v1/vehicles/{id}", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleNumber": "dha-1001",
                                  "company": "Acme Fleet",
                                  "type": "Pickup",
                                  "brand": "Toyota",
                                  "model": "Hilux Revo",
                                  "status": "MAINTENANCE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(vehicleId.intValue())))
                .andExpect(jsonPath("$.vehicleNumber", is("DHA-1001")))
                .andExpect(jsonPath("$.company", is("Acme Fleet")))
                .andExpect(jsonPath("$.type", is("Pickup")))
                .andExpect(jsonPath("$.model", is("Hilux Revo")))
                .andExpect(jsonPath("$.status", is("MAINTENANCE")));

        // Delete
        mockMvc.perform(delete("/api/v1/vehicles/{id}", vehicleId))
                .andExpect(status().isNoContent());

        // Subsequent read returns 404
        mockMvc.perform(get("/api/v1/vehicles/{id}", vehicleId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString(vehicleId.toString())));
    }

    @Test
    void createRejectsDuplicateVehicleNumberWith409Conflict() throws Exception {
        createVehicle("DHA-2002", "Acme Logistics", "Van", "Ford", "Transit", "ACTIVE");

        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleNumber": "  dha-2002  ",
                                  "company": "Other Corp",
                                  "type": "SUV",
                                  "brand": "Honda",
                                  "model": "CR-V",
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")))
                .andExpect(jsonPath("$.message", containsString("DHA-2002")))
                .andExpect(jsonPath("$.path", is("/api/v1/vehicles")));
    }

    @Test
    void updateRejectsDuplicateVehicleNumberOfAnotherVehicleWith409Conflict() throws Exception {
        createVehicle("DHA-3001", "Acme Logistics", "Truck", "Isuzu", "NPR", "ACTIVE");
        Long secondId = createVehicle("DHA-3002", "Acme Logistics", "Van", "Nissan", "NV350", "ACTIVE");

        mockMvc.perform(put("/api/v1/vehicles/{id}", secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleNumber": "dha-3001",
                                  "company": "Acme Logistics",
                                  "type": "Van",
                                  "brand": "Nissan",
                                  "model": "NV350",
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("DHA-3001")));
    }

    @Test
    void createAndUpdateReturn400WithFieldErrorsOnInvalidPayload() throws Exception {
        String invalidJson = """
                {
                  "vehicleNumber": "!",
                  "company": "",
                  "type": " ",
                  "brand": "",
                  "model": "Hilux",
                  "status": ""
                }
                """;

        mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("vehicleNumber")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("company")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("type")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("brand")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("status")));
    }

    @Test
    void readUpdateAndDeleteNonExistentVehicleReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(put("/api/v1/vehicles/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleNumber": "DHA-9999",
                                  "company": "Acme",
                                  "type": "Sedan",
                                  "brand": "Toyota",
                                  "model": "Corolla",
                                  "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(delete("/api/v1/vehicles/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    private Long createVehicle(
            String vehicleNumber,
            String company,
            String type,
            String brand,
            String model,
            String status
    ) throws Exception {
        String payload = """
                {
                  "vehicleNumber": "%s",
                  "company": "%s",
                  "type": "%s",
                  "brand": "%s",
                  "model": "%s",
                  "status": "%s"
                }
                """.formatted(vehicleNumber, company, type, brand, model, status);

        MvcResult result = mockMvc.perform(post("/api/v1/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/vehicles/")))
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        if (location == null || !location.contains("/")) {
            throw new IllegalStateException("Missing Location header");
        }
        return Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
    }
}

