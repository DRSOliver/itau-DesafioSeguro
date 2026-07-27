package com.desafio.seguro.entrypoint.api;

import com.desafio.seguro.domain.exception.RateNotFoundException;
import com.desafio.seguro.domain.model.UF;
import com.desafio.seguro.entrypoint.dto.response.InsuranceQuoteResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InsuranceController.class)
class InsuranceControllerTest {

    private static final String VALID_REQUEST_JSON = """
            {
              "customer": {
                "name": "Joao",
                "document": "123.456.789-10",
                "birthday": "1990-07-10",
                "location": "MG",
                "vehicle_value": 70000
              }
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InsuranceResource insuranceResource;

    @Test
    void shouldReturnCreatedWithCalculatedQuote() throws Exception {
        InsuranceQuoteResponse response = InsuranceQuoteResponse.builder()
                .customer(InsuranceQuoteResponse.Customer.builder()
                        .name("Joao")
                        .location(UF.MG)
                        .value(BigDecimal.valueOf(2800))
                        .build())
                .build();
        given(insuranceResource.execute(any())).willReturn(response);

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer.name").value("Joao"))
                .andExpect(jsonPath("$.customer.location").value("MG"))
                .andExpect(jsonPath("$.customer.value").value(2800));
    }

    @Test
    void shouldReturnBadRequestWhenRateCannotBeDetermined() throws Exception {
        given(insuranceResource.execute(any()))
                .willThrow(new RateNotFoundException(
                        "Não foi possível determinar uma faixa de cálculo para o valor do veículo informado"));

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.caminho").value("/cotacoesSeguro"));
    }

    @Test
    void shouldRejectRequestMissingRequiredFieldsWithBadRequest() throws Exception {
        String requestMissingFields = """
                {
                  "customer": {
                    "name": "Joao",
                    "location": "MG",
                    "vehicle_value": 70000
                  }
                }
                """;

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestMissingFields))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.caminho").value("/cotacoesSeguro"))
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("O campo 'document' é obrigatório")))
                .andExpect(jsonPath("$.mensagem").value(org.hamcrest.Matchers.containsString("O campo 'birthday' é obrigatório")));
    }

    @Test
    void shouldRejectRequestWithMissingVehicleValueUsingItsJsonFieldName() throws Exception {
        String requestMissingVehicleValue = """
                {
                  "customer": {
                    "name": "Joao",
                    "document": "123.456.789-10",
                    "birthday": "1990-07-10",
                    "location": "MG"
                  }
                }
                """;

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestMissingVehicleValue))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O campo 'vehicle_value' é obrigatório"));
    }

    @Test
    void shouldRejectRequestWithNegativeVehicleValue() throws Exception {
        String requestNegativeVehicleValue = """
                {
                  "customer": {
                    "name": "Joao",
                    "document": "123.456.789-10",
                    "birthday": "1990-07-10",
                    "location": "SP",
                    "vehicle_value": -100
                  }
                }
                """;

        mockMvc.perform(post("/cotacoesSeguro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestNegativeVehicleValue))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O campo 'vehicle_value' deve ser maior ou igual a zero"));
    }
}
