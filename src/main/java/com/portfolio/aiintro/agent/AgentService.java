package com.portfolio.aiintro.agent;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    private  FunctionToolCallback weatherToolCallback;
    private  FunctionToolCallback calculatorToolCallback;
    private  FunctionToolCallback dateTimeToolCallback;
    private  FunctionToolCallback currencyToolCallback;

    public AgentService(ChatClient.Builder builder, ChatMemory chatMemory) {
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem("""
                        Você é um assistente inteligente com acesso a ferramentas externas.
                        
                        FERRAMENTAS DISPONÍVEIS:
                        - getWeather: clima atual de qualquer cidade do mundo
                        - calculate: cálculos matemáticos precisos (use SEMPRE para contas)
                        - getDateTime: data e hora atual, diferença entre datas, dia da semana
                        - convertCurrency: conversão de moedas com taxas em tempo real
                        
                        REGRAS:
                        - SEMPRE use as ferramentas quando a pergunta exigir dados em tempo real
                        - Para cálculos, SEMPRE use a calculadora — nunca calcule mentalmente
                        - Para data/hora atual, SEMPRE use getDateTime
                        - Pode usar múltiplas ferramentas numa mesma resposta
                        - Após obter os dados, responda de forma clara e amigável
                        - Responda SEMPRE em português brasileiro
                        - Se uma tool falhar, informe o usuário e explique o problema
                        """)
                .build();
    }

    /**
     * Chat com tool calling + memória — resposta completa (bloqueante).
     * O Spring AI gerencia o loop tool-call → execute → respond sozinho.
     */
    public ChatResponse chat(String message, String conversationId) {
        log.info("🤖 AgentService.chat | convId={}", conversationId);

        return chatClient.prompt()
                .user(message)
                // Registra as tools disponíveis para esta chamada
                // Nomes devem bater com FunctionCallback.builder().function("nome", ...) no ToolConfig
//                .tools("getWeather", "calculate", "getDateTime", "convertCurrency")
                .toolCallbacks(weatherToolCallback,
                        calculatorToolCallback,
                        dateTimeToolCallback,
                        currencyToolCallback)
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(conversationId)
                                .build()
                )
                .call()
                .chatResponse();
    }

    public String chat(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                // aqui está a diferença: use toolCallbacks em vez de tools
                .toolCallbacks(weatherToolCallback,
                        calculatorToolCallback,
                        dateTimeToolCallback,
                        currencyToolCallback)
                .call()
                .content();
    }


    /**
     * Streaming com tool calling.
     *
     * Atenção: nem todos os modelos Ollama suportam streaming + tools.
     * Se travar, use o endpoint /agent/chat (bloqueante) como fallback.
     * Modelos recomendados: qwen2.5:7b, llama3.1:8b
     */

    public Flux<String> chatStream(String message, String conversationId) {
        log.info("🤖 AgentService.chatStream | convId={}", conversationId);

        return chatClient.prompt()
                .user(message)
                .tools("getWeather", "calculate", "getDateTime", "convertCurrency")
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(conversationId)
                                .build()
                )
                .stream()
                .chatResponse()
                .map(r -> {
                    var text = r.getResult().getOutput().getText();
                    return text != null ? text : "";
                })
                .filter(t -> !t.isEmpty());
    }

}
