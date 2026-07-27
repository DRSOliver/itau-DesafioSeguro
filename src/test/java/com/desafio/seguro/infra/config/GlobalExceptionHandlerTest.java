package com.desafio.seguro.infra.config;

import com.desafio.seguro.domain.exception.RateNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldBuildBadRequestResponseListingRequiredFieldsByTheirJsonName() {
        WebRequest request = mock(WebRequest.class);
        given(request.getDescription(false)).willReturn("uri=/cotacoesSeguro");

        BindingResult bindingResult = mock(BindingResult.class);
        given(bindingResult.getFieldErrors()).willReturn(List.of(
                new FieldError("insuranceQuoteRequest", "customer.document", "não deve estar em branco"),
                new FieldError("insuranceQuoteRequest", "customer.vehicleValue", "não deve ser nulo")
        ));
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        given(exception.getBindingResult()).willReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = handler.handleValidation(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("status", 400)
                .containsEntry("erro", "Requisição Inválida")
                .containsEntry("caminho", "/cotacoesSeguro");
        assertThat((String) response.getBody().get("mensagem"))
                .contains("O campo 'document' é obrigatório")
                .contains("O campo 'vehicle_value' é obrigatório");
    }

    @Test
    void shouldBuildBadRequestResponseForRateNotFoundException() {
        WebRequest request = mock(WebRequest.class);
        given(request.getDescription(false)).willReturn("uri=/cotacoesSeguro");
        RateNotFoundException exception = new RateNotFoundException("mensagem de erro");

        ResponseEntity<Map<String, Object>> response = handler.handleRateNotFound(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("status", 400)
                .containsEntry("erro", "Requisição Inválida")
                .containsEntry("mensagem", "mensagem de erro")
                .containsEntry("caminho", "/cotacoesSeguro");
        assertThat(response.getBody().get("dataHora")).isInstanceOf(LocalDateTime.class);
    }

    @Test
    void shouldBuildInternalServerErrorResponseForGenericException() {
        WebRequest request = mock(WebRequest.class);
        given(request.getDescription(false)).willReturn("uri=/cotacoesSeguro");
        Exception exception = new IllegalStateException("erro inesperado");

        ResponseEntity<Map<String, Object>> response = handler.handleGeneric(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody())
                .containsEntry("status", 500)
                .containsEntry("erro", "Erro Interno do Servidor")
                .containsEntry("mensagem", "erro inesperado")
                .containsEntry("caminho", "/cotacoesSeguro");
    }
}
