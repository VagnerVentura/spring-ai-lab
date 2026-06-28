package com.portfolio.aiintro.controller;

import com.portfolio.aiintro.agent.AgentService;
import com.portfolio.aiintro.dto.ChatRequest;
import com.portfolio.aiintro.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AgentController — endpoints do agente com Tool Calling.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  POST /api/agent/chat           Resposta completa JSON + tools   │
 * │  POST /api/agent/chat/stream    Streaming SSE + tools            │
 * │  GET  /api/agent/tools          Catalogo das tools disponíveis   │
 * │  GET  /api/agent/examples       Exemplos de perguntas para testar│
 * └──────────────────────────────────────────────────────────────────┘
 */

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {

        String convId = resolveId(request.conversationId());
        var response = agentService.chat(request.message(), convId);

        String text = response.getResult().getOutput().getText();
        String model = response.getMetadata().getModel();
        long tokens = response.getMetadata().getUsage().getTotalTokens();

        return ResponseEntity.ok(new ChatResponse(text, model, tokens, convId));

    }

    /**
     * POST /api/agent/chat/stream
     *
     * Streaming com tool calling — veja o modelo "pensando" em tempo real.
     *
     * curl -N -X POST http://localhost:8080/api/agent/chat/stream \
     *   -H "Content-Type: application/json" \
     *   -d '{"message":"Quanto é 20% de 4750 e qual o clima em Londres?","conversationId":"s1"}'
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody ChatRequest request) {
        String convId = resolveId(request.conversationId());
        return agentService.chatStream(request.message(), convId);
    }

    /**
     * GET /api/agent/tools
     * Lista o catálogo de tools disponíveis com exemplos de uso.
     */
    @GetMapping("/tools")
    public ResponseEntity<List<Map<String, String>>> listTools() {
        return ResponseEntity.ok(List.of(
                Map.of(
                        "name",    "getWeather",
                        "desc",    "Clima atual de qualquer cidade",
                        "example", "Qual o clima em São Paulo agora?",
                        "api",     "wttr.in (gratuita, sem API key)"
                ),
                Map.of(
                        "name",    "calculate",
                        "desc",    "Cálculos matemáticos precisos",
                        "example", "Quanto é 15% de 4.750?",
                        "api",     "Lógica local Java"
                ),
                Map.of(
                        "name",    "getDateTime",
                        "desc",    "Data/hora atual, diferença entre datas",
                        "example", "Que dia da semana é hoje? Quantos dias faltam para o Natal?",
                        "api",     "Relógio do servidor"
                ),
                Map.of(
                        "name",    "convertCurrency",
                        "desc",    "Conversão de moedas em tempo real",
                        "example", "Converta 1000 dólares para reais",
                        "api",     "open.er-api.com (gratuita, sem API key)"
                )
        ));
    }

    /**
     * GET /api/agent/examples
     * Sugestões de perguntas para demonstrar o agente.
     */
    @GetMapping("/examples")
    public ResponseEntity<Map<String, Object>> examples() {

        return ResponseEntity.ok(Map.of(
                "single_toll", List.of(
                        "Qual o clima em Tóquio agora?",
                        "Que dia da semana é hoje?",
                        "Quanto é raiz quadrada de 225?",
                        "Converta 500 euros para reais",
                        "Quantos dias faltam para 31 de dezembro?"
                ),
                "multi_toll", List.of(
                        "Qual o clima em Nova York e converta 200 USD para BRL?",
                        "Que dia da semana é hoje e quanto é 20% de 850?",
                        "Clima em Paris e quanto vale 100 EUR em JPY?"
                )
        ));

    }

    private String resolveId(String id) {
        return (id != null && !id.isBlank()) ? id : UUID.randomUUID().toString();
    }

}
