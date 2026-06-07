package com.portfolio.aiintro.tools;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.function.Function;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  CalculatorTool — caso clássico de Tool Calling                  ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║  LLMs erram cálculos! Especialmente com decimais e              ║
 * ║  porcentagens. Esta tool garante precisão matemática.            ║
 * ║                                                                  ║
 * ║  Operações: add, subtract, multiply, divide,                     ║
 * ║             power, sqrt, modulo, percentage                      ║
 * ║                                                                  ║
 * ║  Teste: "Quanto é 15% de 3.750?"                                ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Component
public class CalculatorTool implements Function<CalculatorTool.Request, CalculatorTool.Response> {

    private static final Logger log = LoggerFactory.getLogger(CalculatorTool.class);

    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription(
                "Operação: 'add' (soma), 'subtract' (subtração), 'multiply' (multiplicação), " +
                "'divide' (divisão), 'power' (a elevado a b), 'sqrt' (raiz quadrada de a), " +
                "'modulo' (resto de a dividido por b), 'percentage' (a% de b)"
            )
            String operation,

            @JsonProperty(required = true)
            @JsonPropertyDescription("Primeiro número (operando A)")
            double a,

            @JsonProperty(required = false)
            @JsonPropertyDescription("Segundo número (operando B). Não obrigatório para sqrt.")
            Double b
    ) {}

    public record Response(
            String operation,
            double a,
            Double b,
            double result,
            String formatted,
            boolean success,
            String error
    ) {}

    @Override
    public Response apply(Request req) {
        log.info("🧮 CalculatorTool → {} ({}, {})", req.operation(), req.a(), req.b());

        try {
            double result = switch (req.operation().toLowerCase()) {
                case "add"        -> req.a() + req.b();
                case "subtract"   -> req.a() - req.b();
                case "multiply"   -> req.a() * req.b();
                case "divide"     -> {
                    if (req.b() == null || req.b() == 0) throw new ArithmeticException("Divisão por zero");
                    yield req.a() / req.b();
                }
                case "power"      -> Math.pow(req.a(), req.b() != null ? req.b() : 2);
                case "sqrt"       -> {
                    if (req.a() < 0) throw new ArithmeticException("Raiz de número negativo");
                    yield Math.sqrt(req.a());
                }
                case "modulo"     -> req.a() % req.b();
                case "percentage" -> (req.a() / 100.0) * req.b();
                default -> throw new IllegalArgumentException("Operação desconhecida: " + req.operation());
            };

            // Formata: remove casas decimais desnecessárias
            String fmt = (result == Math.floor(result) && !Double.isInfinite(result))
                    ? String.valueOf((long) result)
                    : String.format("%.4f", result).replaceAll("0+$", "").replaceAll("\\.$", "");

            log.info("✅ Resultado: {}", fmt);
            return new Response(req.operation(), req.a(), req.b(), result, fmt, true, null);

        } catch (Exception e) {
            log.error("❌ CalculatorTool falhou: {}", e.getMessage());
            return new Response(req.operation(), req.a(), req.b(), 0, null, false, e.getMessage());
        }
    }
}
