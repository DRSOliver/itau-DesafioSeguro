package com.desafio.seguro.entrypoint.api;

import com.desafio.seguro.entrypoint.dto.request.InsuranceQuoteRequest;
import com.desafio.seguro.entrypoint.dto.response.InsuranceQuoteResponse;

public interface InsuranceResource {
    InsuranceQuoteResponse execute(InsuranceQuoteRequest request);
}
