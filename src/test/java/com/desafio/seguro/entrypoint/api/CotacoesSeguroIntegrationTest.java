package com.desafio.seguro.entrypoint.api;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CotacoesSeguroIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({
            "SP, 70000,  3500.0",
            "MG, 70000,  2800.0",
            "RJ, 85000,  4675.0",
            "MG, 100000, 6000.0"
    })
    void shouldCalculateInsuranceQuoteEndToEnd(String location, String vehicleValue, double expectedValue) throws Exception {
        String requestJson = """
                {
                  "customer": {
                    "name": "Joao",
                    "document": "123.456.789-10",
                    "birthday": "1990-07-10",
                    "location": "%s",
                    "vehicle_value": %s
                  }
                }
                """.formatted(location, vehicleValue);

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer.name").value("Joao"))
                .andExpect(jsonPath("$.customer.location").value(location))
                .andExpect(jsonPath("$.customer.value").value(expectedValue));
    }
}
