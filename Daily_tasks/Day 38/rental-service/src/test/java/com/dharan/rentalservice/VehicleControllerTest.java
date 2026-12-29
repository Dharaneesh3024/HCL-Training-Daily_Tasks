package com.dharan.rentalservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
@Transactional
@WithMockUser(roles = "ADMIN")
class VehicleControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsOnlyActiveVehicles() throws Exception {
        mvc.perform(get("/api/v1/vehicles")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(23));
    }

    @Test
    void filtersByCategory() throws Exception {
        mvc.perform(get("/api/v1/vehicles").param("category", "SUV"))
                .andExpect(jsonPath("$.totalElements").value(11));
    }

    @Test
    void filtersByCategoryAndBranch() throws Exception {
        mvc.perform(get("/api/v1/vehicles").param("category", "SUV").param("branch", "chennai central"))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void pageIsSortedAndSized() throws Exception {
        mvc.perform(get("/api/v1/vehicles").param("size", "5").param("page", "1").param("sortBy", "dailyRate").param("dir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalPages").value(5));
    }

    @Test
    void sortingByAnUnknownFieldReturns400() throws Exception {
        mvc.perform(get("/api/v1/vehicles").param("sortBy", "version")).andExpect(status().isBadRequest());
    }

    @Test
    void branchesShowVehicleCounts() throws Exception {
        mvc.perform(get("/api/v1/branches"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].name").value("Chennai Central"))
                .andExpect(jsonPath("$[0].vehicleCount").value(5));
    }

    @Test
    void bookingIsCreatedPricedAndListed() throws Exception {
        String body = "{\"customerId\":1,\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-04\"}";
        mvc.perform(post("/api/v1/vehicles/1/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.rentalAmount").value(5400))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
        mvc.perform(get("/api/v1/vehicles/1/bookings"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].customerId").value(1));
    }

    @Test
    void overlappingBookingReturns409AndCancelFreesTheDates() throws Exception {
        String first = "{\"customerId\":1,\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-04\"}";
        String clash = "{\"customerId\":2,\"startDate\":\"2027-03-03\",\"endDate\":\"2027-03-05\"}";
        String created = mvc.perform(post("/api/v1/vehicles/1/bookings").contentType(MediaType.APPLICATION_JSON).content(first))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int bookingId = JsonPath.read(created, "$.id");
        mvc.perform(post("/api/v1/vehicles/1/bookings").contentType(MediaType.APPLICATION_JSON).content(clash))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/vehicles/1/bookings/" + bookingId + "/cancel")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/vehicles/1/bookings").contentType(MediaType.APPLICATION_JSON).content(clash))
                .andExpect(status().isCreated());
    }

    @Test
    void bookingDuringMaintenanceReturns409() throws Exception {
        String body = "{\"customerId\":1,\"startDate\":\"2026-12-22\",\"endDate\":\"2026-12-26\"}";
        mvc.perform(post("/api/v1/vehicles/2/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void bookingWithUnknownCustomerReturns422() throws Exception {
        String body = "{\"customerId\":99,\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-04\"}";
        mvc.perform(post("/api/v1/vehicles/1/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        String body = "{\"plate\":\"TN09ZZ0001\",\"model\":\"Tata Nexon\",\"category\":\"SUV\",\"branch\":\"Chennai Central\",\"dailyRate\":2800,\"active\":true}";
        mvc.perform(post("/api/v1/vehicles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
    }

    @Test
    void duplicatePlateReturns409() throws Exception {
        String body = "{\"plate\":\"TN01AA1000\",\"model\":\"Copy\",\"category\":\"SUV\",\"branch\":\"Chennai Central\",\"dailyRate\":2800,\"active\":true}";
        mvc.perform(post("/api/v1/vehicles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidPlateReturns400ProblemDetail() throws Exception {
        String body = "{\"plate\":\"tn01ab\",\"model\":\"Tata Nexon\",\"category\":\"SUV\",\"branch\":\"Chennai Central\",\"dailyRate\":2800,\"active\":true}";
        mvc.perform(post("/api/v1/vehicles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("plate"));
    }

    @Test
    void unknownBranchReturns422() throws Exception {
        String body = "{\"plate\":\"TN09ZZ0003\",\"model\":\"Tata Nexon\",\"category\":\"SUV\",\"branch\":\"Nowhere\",\"dailyRate\":2800,\"active\":true}";
        mvc.perform(post("/api/v1/vehicles").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void quoteWithoutDaysReturns400() throws Exception {
        mvc.perform(get("/api/v1/vehicles/1/quote")).andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturns204ThenGetReturns404() throws Exception {
        mvc.perform(delete("/api/v1/vehicles/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/vehicles/1")).andExpect(status().isNotFound());
    }

    @Test
    void patchChangesOnlySentFields() throws Exception {
        mvc.perform(patch("/api/v1/vehicles/1").contentType(MediaType.APPLICATION_JSON).content("{\"dailyRate\":1900}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyRate").value(1900))
                .andExpect(jsonPath("$.model").value("Maruti Swift"));
    }

    @Test
    void maintenanceBlockCreateAndOverlap() throws Exception {
        String first = "{\"startDate\":\"2026-12-20\",\"endDate\":\"2026-12-22\",\"reason\":\"Service\"}";
        String clash = "{\"startDate\":\"2026-12-21\",\"endDate\":\"2026-12-25\",\"reason\":\"Tyres\"}";
        mvc.perform(post("/api/v1/vehicles/1/maintenance-blocks").contentType(MediaType.APPLICATION_JSON).content(first))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
        mvc.perform(post("/api/v1/vehicles/1/maintenance-blocks").contentType(MediaType.APPLICATION_JSON).content(clash))
                .andExpect(status().isConflict());
    }

    @Test
    void quoteBeyondDevLimitIsRejected() throws Exception {
        mvc.perform(get("/api/v1/vehicles/1/quote").param("days", "8")).andExpect(status().isBadRequest());
    }

    @Test
    void settingsShowDevValues() throws Exception {
        mvc.perform(get("/api/v1/settings"))
                .andExpect(jsonPath("$.activeProfiles[0]").value("dev"))
                .andExpect(jsonPath("$.rental.maxBookingDays").value(7));
    }
}
