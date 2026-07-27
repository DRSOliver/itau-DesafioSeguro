package com.desafio.seguro.entrypoint.api;

import com.desafio.seguro.entrypoint.dto.request.InsuranceQuoteRequest;
import com.desafio.seguro.entrypoint.dto.response.InsuranceQuoteResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cotacoesSeguro")
public class InsuranceController {

    private final InsuranceResource insuranceResource;

    @PostMapping
    public ResponseEntity<InsuranceQuoteResponse> execute(@Valid @RequestBody InsuranceQuoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(insuranceResource.execute(request));
    }
}
