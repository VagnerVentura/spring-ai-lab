package com.portfolio.aiintro.tools;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.function.Function;

/**
 * CurrencyTool — conversão de moedas com taxas em tempo real.
 *
 * Usa open.er-api.com — gratuita, sem API key, atualizada a cada hora.
 *
 * Moedas: USD, BRL, EUR, GBP, JPY, ARS, CLP, etc.
 *
 * Teste: "Converta 500 dólares para reais"
 */
@Component
public class CurrencyTool implements Function<CurrencyTool.Request, CurrencyTool.Response> {

    private static final Logger log = LoggerFactory.getLogger(CurrencyTool.class);

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://open.er-api.com/v6")
            .build();

    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription("Moeda de origem. Código ISO 4217. Ex: 'USD', 'EUR', 'BRL', 'GBP'")
            String from,

            @JsonProperty(required = true)
            @JsonPropertyDescription("Moeda de destino. Código ISO 4217. Ex: 'BRL', 'USD', 'EUR'")
            String to,

            @JsonProperty(required = true)
            @JsonPropertyDescription("Valor a converter. Ex: 100.0")
            double amount
    ) {}

    public record Response(
            String from,
            String to,
            double amount,
            double rate,
            double converted,
            String formatted,
            boolean success,
            String error
    ) {}

    @Override
    public Response apply(Request req) {
        log.info("💱 CurrencyTool → {} {} para {}", req.amount(), req.from(), req.to());

        try {
            var api = restClient.get()
                    .uri("/latest/{from}", req.from().toUpperCase())
                    .retrieve()
                    .body(ExchangeResponse.class);

            if (api == null || api.rates() == null) {
                return err(req, "API de câmbio sem dados");
            }

            Double rate = api.rates().get(req.to().toUpperCase());
            if (rate == null) return err(req, "Moeda não encontrada: " + req.to());

            double converted = req.amount() * rate;
            String fmt = String.format("%.2f %s = %.2f %s (taxa: 1 %s = %.4f %s)",
                    req.amount(), req.from().toUpperCase(),
                    converted, req.to().toUpperCase(),
                    req.from().toUpperCase(), rate, req.to().toUpperCase());

            log.info("✅ {}", fmt);
            return new Response(req.from().toUpperCase(), req.to().toUpperCase(),
                    req.amount(), rate, converted, fmt, true, null);

        } catch (Exception e) {
            log.error("❌ CurrencyTool falhou: {}", e.getMessage());
            return err(req, e.getMessage());
        }
    }

    private Response err(Request req, String msg) {
        return new Response(req.from(), req.to(), req.amount(), 0, 0, null, false, msg);
    }

    record ExchangeResponse(
            String result,
            @JsonProperty("base_code") String baseCode,
            Map<String, Double> rates
    ) {}
}
