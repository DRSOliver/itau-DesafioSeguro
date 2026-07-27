package com.desafio.seguro.infra.config;

import com.desafio.seguro.domain.exception.RateNotFoundException;
import com.desafio.seguro.entrypoint.dto.request.InsuranceQuoteRequest;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(this::describeRequiredField)
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildBody(HttpStatus.BAD_REQUEST, "Requisição Inválida", mensagem, request));
    }

    @ExceptionHandler(RateNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleRateNotFound(RateNotFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildBody(HttpStatus.BAD_REQUEST, "Requisição Inválida", ex.getMessage(), request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleNotReadable(HttpMessageNotReadableException ex, WebRequest request) {
        Throwable causaEspecifica = ex.getMostSpecificCause();
        String mensagem = causaEspecifica.getMessage() != null
                ? causaEspecifica.getMessage()
                : "Corpo da requisição inválido ou mal formatado";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildBody(HttpStatus.BAD_REQUEST, "Requisição Inválida", mensagem, request));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFound(NoResourceFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(buildBody(HttpStatus.NOT_FOUND, "Recurso Não Encontrado", ex.getMessage(), request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, WebRequest request) {
        log.error("Erro ao processar requisição", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildBody(HttpStatus.INTERNAL_SERVER_ERROR, "Erro Interno do Servidor", ex.getMessage(), request));
    }

    private String describeRequiredField(FieldError error) {
        if ("PositiveOrZero".equals(error.getCode())) {
            return "O campo '%s' deve ser maior ou igual a zero".formatted(jsonFieldName(error));
        }
        return "O campo '%s' é obrigatório".formatted(jsonFieldName(error));
    }

    private String jsonFieldName(FieldError error) {
        Class<?> type = InsuranceQuoteRequest.class;
        Field field = null;
        for (String segment : error.getField().split("\\.")) {
            field = ReflectionUtils.findField(type, segment);
            if (field == null) {
                return segment;
            }
            type = field.getType();
        }
        JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
        return jsonProperty != null ? jsonProperty.value() : field.getName();
    }

    private Map<String, Object> buildBody(HttpStatus status, String erro, String mensagem, WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("dataHora", LocalDateTime.now());
        body.put("status", status.value());
        body.put("erro", erro);
        body.put("mensagem", mensagem);
        body.put("caminho", request.getDescription(false).replace("uri=", ""));
        return body;
    }
}
