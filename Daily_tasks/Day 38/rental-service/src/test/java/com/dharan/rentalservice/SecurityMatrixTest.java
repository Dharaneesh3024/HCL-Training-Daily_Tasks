package com.dharan.rentalservice;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
@Transactional
class SecurityMatrixTest {

    private static final String VEHICLE = "{\"plate\":\"TN09ZZ0001\",\"model\":\"Tata Nexon\",\"category\":\"SUV\","
            + "\"branch\":\"Chennai Central\",\"dailyRate\":2800,\"active\":true}";
    private static final String BLOCK = "{\"startDate\":\"2029-05-01\",\"endDate\":\"2029-05-03\",\"reason\":\"Service\"}";
    private static final String BOOKING_1 = "{\"customerId\":1,\"startDate\":\"2029-06-01\",\"endDate\":\"2029-06-03\"}";
    private static final String BOOKING_2 = "{\"customerId\":2,\"startDate\":\"2029-06-10\",\"endDate\":\"2029-06-12\"}";

    @Autowired
    private MockMvc mvc;

    private static JwtRequestPostProcessor as(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static JwtRequestPostProcessor customer(int customerId) {
        return as("CUSTOMER").jwt(j -> j.claim("customerId", customerId));
    }

    @Test
    void noTokenGivesJson401() throws Exception {
        mvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.instance").value("/api/v1/vehicles"));
    }

    @Test
    void garbageBearerTokenGivesJson401() throws Exception {
        mvc.perform(get("/api/v1/vehicles").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    @Test
    void everyRoleCanReadTheCatalogue() throws Exception {
        for (String role : new String[] {"ADMIN", "STAFF", "CUSTOMER"}) {
            mvc.perform(get("/api/v1/vehicles").with(as(role))).andExpect(status().isOk());
            mvc.perform(get("/api/v1/vehicles/1").with(as(role))).andExpect(status().isOk());
            mvc.perform(get("/api/v1/branches").with(as(role))).andExpect(status().isOk());
        }
    }

    @Test
    void customerCannotChangeTheCatalogue() throws Exception {
        mvc.perform(post("/api/v1/vehicles").with(as("CUSTOMER")).contentType(MediaType.APPLICATION_JSON).content(VEHICLE))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(patch("/api/v1/vehicles/1").with(as("CUSTOMER")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dailyRate\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/vehicles/1").with(as("CUSTOMER"))).andExpect(status().isForbidden());
    }

    @Test
    void staffCanCreateButNotDeleteVehicles() throws Exception {
        mvc.perform(post("/api/v1/vehicles").with(as("STAFF")).contentType(MediaType.APPLICATION_JSON).content(VEHICLE))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/v1/vehicles/1").with(as("STAFF"))).andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAndDeleteVehicles() throws Exception {
        mvc.perform(post("/api/v1/vehicles").with(as("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(VEHICLE))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/v1/vehicles/5").with(as("ADMIN"))).andExpect(status().is2xxSuccessful());
    }

    @Test
    void maintenanceIsForStaffAndAdminOnly() throws Exception {
        mvc.perform(get("/api/v1/vehicles/1/maintenance-blocks").with(as("CUSTOMER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/vehicles/1/maintenance-blocks").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content(BLOCK))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/vehicles/1/maintenance-blocks").with(as("STAFF"))).andExpect(status().isOk());
        mvc.perform(post("/api/v1/vehicles/1/maintenance-blocks").with(as("STAFF"))
                        .contentType(MediaType.APPLICATION_JSON).content(BLOCK))
                .andExpect(status().isCreated());
    }

    @Test
    void customerBooksOnlyForOwnCustomerId() throws Exception {
        mvc.perform(post("/api/v1/vehicles/1/bookings").with(customer(1))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING_1))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/vehicles/1/bookings").with(customer(1))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING_2))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void customerTokenWithoutCustomerIdCannotBook() throws Exception {
        mvc.perform(post("/api/v1/vehicles/1/bookings").with(as("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING_1))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffBooksForAnyCustomer() throws Exception {
        mvc.perform(post("/api/v1/vehicles/1/bookings").with(as("STAFF"))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING_2))
                .andExpect(status().isCreated());
    }

    @Test
    void vehicleBookingListIsNotForCustomers() throws Exception {
        mvc.perform(get("/api/v1/vehicles/1/bookings").with(customer(1))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/vehicles/1/bookings").with(as("STAFF"))).andExpect(status().isOk());
    }

    @Test
    void customerReadsAndCancelsOnlyOwnBooking() throws Exception {
        String location = mvc.perform(post("/api/v1/vehicles/1/bookings").with(customer(1))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOKING_1))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        String bookingPath = location.substring(location.indexOf("/api/v1/"));

        mvc.perform(get(bookingPath).with(customer(1))).andExpect(status().isOk());
        mvc.perform(get(bookingPath).with(customer(2)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(post(bookingPath + "/cancel").with(customer(2)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(post(bookingPath + "/cancel").with(customer(1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void customerListsOnlyOwnBookings() throws Exception {
        mvc.perform(get("/api/v1/customers/1/bookings").with(customer(1))).andExpect(status().isOk());
        mvc.perform(get("/api/v1/customers/2/bookings").with(customer(1)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mvc.perform(get("/api/v1/customers/2/bookings").with(as("STAFF"))).andExpect(status().isOk());
    }

    @Test
    void settingsAndActuatorAreRestricted() throws Exception {
        mvc.perform(get("/api/v1/settings").with(as("CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/settings").with(as("STAFF"))).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/actuator/env").with(as("STAFF"))).andExpect(status().isForbidden());
    }

    @Test
    void swaggerDocsStayPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void unknownPathsAreDenied() throws Exception {
        mvc.perform(get("/api/v1/secret").with(as("ADMIN"))).andExpect(status().isForbidden());
    }
}
