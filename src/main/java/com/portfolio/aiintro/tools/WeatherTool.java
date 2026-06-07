package com.portfolio.aiintro.tools;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Function;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  CONCEITO: Tool Calling                                          ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║  O LLM não executa código — ele DECIDE qual tool usar e com     ║
 * ║  quais argumentos. O Spring AI executa e devolve o resultado.   ║
 * ║                                                                  ║
 * ║  O fluxo completo:                                               ║
 * ║  1. Usuário: "Qual o clima em São Paulo?"                        ║
 * ║  2. LLM lê os @JsonPropertyDescription das tools disponíveis    ║
 * ║  3. LLM decide: usar WeatherTool com city="São Paulo"           ║
 * ║  4. Spring AI chama WeatherTool.apply(new Request("São Paulo")) ║
 * ║  5. WeatherTool faz HTTP para wttr.in e retorna dados reais     ║
 * ║  6. LLM recebe o resultado e gera resposta em linguagem natural ║
 * ║                                                                  ║
 * ║  Usa wttr.in — API pública, gratuita, sem API key.              ║
 * ║  Usa RestClient (síncrono) — tools precisam ser síncronas.      ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Component
public class WeatherTool implements Function<WeatherTool.Request, WeatherTool.Response> {

    private static final Logger log = LoggerFactory.getLogger(WeatherTool.class);

    // RestClient síncrono — tools não podem ser reativas (Flux/Mono)
    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://wttr.in")
            .build();

    /**
     * Request — campos que o LLM preenche automaticamente.
     * Os @JsonPropertyDescription viram o "manual de uso" que o modelo lê.
     */
    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription("Nome da cidade em português ou inglês. Ex: 'São Paulo', 'London', 'Tokyo'")
            String city
    ) {}

    public record Response(
            String city,
            String temperatureC,
            String feelsLikeC,
            String humidity,
            String windKmph,
            String description,
            boolean success,
            String error
    ) {}

    @Override
    public Response apply(Request request) {
        String city = request.city() != null ? request.city() : "São Paulo";
        log.info("🌤️  WeatherTool chamada → cidade='{}'", city);

        try {
            // wttr.in com format=j1 retorna JSON estruturado
            var data = restClient.get()
                    .uri("/{city}?format=j1", city)
                    .retrieve()
                    .body(WttrResponse.class);

            if (data == null || data.currentCondition() == null || data.currentCondition().isEmpty()) {
                return new Response(city, null, null, null, null, null, false, "Sem dados para: " + city);
            }

            var cur  = data.currentCondition().get(0);
            var desc = (cur.weatherDesc() != null && !cur.weatherDesc().isEmpty())
                    ? cur.weatherDesc().get(0).value() : "N/A";

            log.info("✅ Clima obtido: {}°C, {}", cur.tempC(), desc);
            return new Response(city, cur.tempC() + "°C", cur.feelsLikeC() + "°C",
                    cur.humidity() + "%", cur.windspeedKmph() + " km/h", desc, true, null);

        } catch (Exception e) {
            log.error("❌ WeatherTool falhou: {}", e.getMessage());
            return new Response(city, null, null, null, null, null, false, e.getMessage());
        }
    }

    // Mapeamento do JSON do wttr.in
    record WttrResponse(
            @JsonProperty("current_condition") List<CurrentCondition> currentCondition
    ) {}

    record CurrentCondition(
            String tempC,
            String feelsLikeC,
            String humidity,
            String windspeedKmph,
            @JsonProperty("weatherDesc") List<LangValue> weatherDesc
    ) {}

    record LangValue(String value) {}
}
