package com.desafio.seguro.application.service;

import com.desafio.seguro.domain.exception.RateNotFoundException;
import com.desafio.seguro.domain.model.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

@Slf4j
@Component
public class CalculateInsuranceService {

    private static final BigDecimal SEVENTY_THOUSAND = BigDecimal.valueOf(70000);
    private static final BigDecimal ONE_HUNDRED_THOUSAND = BigDecimal.valueOf(100000);

    private static final List<RateRule> RATE_RULES = List.of(
            new RateRule(c -> c.vehicle().value().compareTo(SEVENTY_THOUSAND) <= 0 && c.isFromSaoPaulo(), BigDecimal.valueOf(0.05)),
            new RateRule(c -> c.vehicle().value().compareTo(SEVENTY_THOUSAND) <= 0, BigDecimal.valueOf(0.04)),
            new RateRule(c -> c.vehicle().value().compareTo(SEVENTY_THOUSAND) > 0 && c.vehicle().value().compareTo(ONE_HUNDRED_THOUSAND) < 0, BigDecimal.valueOf(0.055)),
            new RateRule(c -> c.vehicle().value().compareTo(ONE_HUNDRED_THOUSAND) >= 0, BigDecimal.valueOf(0.06))
    );

    public BigDecimal execute(Customer customer) {
        BigDecimal rate = RATE_RULES.stream()
                .filter(rule -> rule.condition().test(customer))
                .findFirst()
                .map(RateRule::rate)
                .orElseThrow(() -> {
                    log.warn("Faixa não encontrada pra veiculo_value={}", customer.vehicle().value());
                    return new RateNotFoundException("Não foi possível determinar uma faixa de cálculo para o valor do veículo informado");
                });

        BigDecimal value = customer.vehicle().value().multiply(rate);
        log.info("Cotacao calculada - cliente: {}, cidade: {}, valor: {}", customer.name(), customer.location(), value);
        return value;
    }

    private record RateRule(Predicate<Customer> condition, BigDecimal rate) {
    }
}
