package com.juanvrz.mortgagesim.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class SimulationControllerTest {

    private static final String VALID = """
            {"housePrice": 250000, "purchaseCostsRate": 0.10, "initialSavings": 300000,
             "monthlyBudget": 1200, "downPaymentRate": 0.20, "mortgageRate": 0.0307,
             "mortgageYears": 30, "investmentReturn": 0.05, "propertyAppreciation": 0.02,
             "inflation": 0.02, "cashBuffer": 10000, "simulationYears": 30}
            """;

    @Autowired
    private MockMvc mockMvc;

    private ResultActions simulate(String body) throws Exception {
        return mockMvc.perform(post("/api/simulations").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void returnsBothPlansAndEveryHorizon() throws Exception {
        simulate(VALID)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loanAmount").value(200000.0))
                .andExpect(jsonPath("$.plans", hasSize(2)))
                .andExpect(jsonPath("$.plans[0].yearlySnapshots", hasSize(31)))
                .andExpect(jsonPath("$.horizons[*].years").value(org.hamcrest.Matchers.contains(5, 15, 30)))
                .andExpect(jsonPath("$.scenarios", hasSize(4)));
    }

    @Test
    void reportsInvalidFields() throws Exception {
        simulate(VALID.replace("\"housePrice\": 250000", "\"housePrice\": -1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors.housePrice").exists());
    }

    @Test
    void rejectsMissingFields() throws Exception {
        simulate("{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.initialSavings").exists());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        simulate("not json").andExpect(status().isBadRequest());
    }

    @Test
    void explainsWhenSavingsCannotBuyTheHouse() throws Exception {
        simulate(VALID.replace("300000", "100000"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("CANNOT_BUY_IN_CASH"));
    }
}
