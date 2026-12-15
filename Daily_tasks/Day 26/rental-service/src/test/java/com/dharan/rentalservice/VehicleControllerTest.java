package com.dharan.rentalservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class VehicleControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsOnlyActiveVehicles() throws Exception {
        mvc.perform(get("/api/vehicles")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void quoteBeyondDevLimitIsRejected() throws Exception {
        mvc.perform(get("/api/vehicles/1/quote").param("days", "8")).andExpect(status().isBadRequest());
    }

    @Test
    void settingsShowDevValues() throws Exception {
        mvc.perform(get("/api/settings"))
                .andExpect(jsonPath("$.activeProfiles[0]").value("dev"))
                .andExpect(jsonPath("$.rental.maxBookingDays").value(7));
    }
}
