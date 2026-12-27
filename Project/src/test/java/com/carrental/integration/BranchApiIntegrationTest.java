package com.carrental.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.UserRepository;

/**
 * Demonstrates Integration Testing concepts:
 * - @SpringBootTest (loads the full Spring application context)
 * - Testcontainers basics (@Testcontainers, @Container MySQLContainer, @DynamicPropertySource)
 *   Note: disabledWithoutDocker = true skips this class cleanly if Docker is not running.
 * - MockMvc for REST API & Spring Security role testing (200, 201, 400, 403)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@DisplayName("Branch API Integration Tests")
class BranchApiIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("car_rental_test")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private MaintenanceRepository maintenanceRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        rentalRepository.deleteAll();
        maintenanceRepository.deleteAll();
        carRepository.deleteAll();
        branchRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("MockMvc: unauthenticated access to protected endpoint is rejected")
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/branches"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("MockMvc: public registration endpoint creates a customer user (201 Created)")
    void shouldRegisterUserSuccessfully() throws Exception {
        String payload = """
                {
                  "name": "Test Customer",
                  "email": "customer@test.com",
                  "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "customer@test.com", roles = {"CUSTOMER"})
    @DisplayName("MockMvc Security: CUSTOMER cannot create a branch (403 Forbidden)")
    void customerCannotCreateBranch() throws Exception {
        String payload = """
                {
                  "name": "Unauthorized Hub",
                  "address": "1 Test Street",
                  "city": "Bengaluru",
                  "phone": "080-99999999"
                }
                """;

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    @DisplayName("MockMvc + MySQL Testcontainer: ADMIN creates branch and fetches it paged")
    void adminCanCreateAndFetchBranchPaged() throws Exception {
        String payload = """
                {
                  "name": "Downtown Hub",
                  "address": "120 MG Road",
                  "city": "Bengaluru",
                  "phone": "080-41112200"
                }
                """;

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Downtown Hub"))
                .andExpect(jsonPath("$.city").value("Bengaluru"));

        mockMvc.perform(get("/api/branches/paged")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Downtown Hub"));
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = {"ADMIN"})
    @DisplayName("MockMvc Validation: blank branch fields return 400 Bad Request")
    void shouldReturnBadRequestForInvalidBranchPayload() throws Exception {
        String invalidPayload = """
                {
                  "name": "",
                  "address": "",
                  "city": "",
                  "phone": ""
                }
                """;

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.city").exists());
    }
}
