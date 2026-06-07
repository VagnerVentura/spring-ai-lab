package com.portfolio.aiintro.config;

import com.portfolio.aiintro.tools.CalculatorTool;
import com.portfolio.aiintro.tools.CurrencyTool;
import com.portfolio.aiintro.tools.DateTimeTool;
import com.portfolio.aiintro.tools.WeatherTool;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  ToolConfig — Registro das Tools no Spring AI                    ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║                                                                  ║
 * ║  Cada FunctionCallback expõe uma Function<> como "tool":         ║
 * ║  - name:        identificador que o LLM usa para chamar          ║
 * ║  - description: texto que o LLM lê para DECIDIR quando usar     ║
 * ║  - inputType:   classe do Request → vira o JSON schema           ║
 * ║                                                                  ║
 * ║  A description é o campo mais crítico:                           ║
 * ║  vaga → modelo escolhe tool errada ou ignora                     ║
 * ║  precisa → modelo escolhe certinho                               ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Configuration
public class ToolConfig {

    @Bean
    public FunctionCallback weatherToolCallback(WeatherTool tool) {
        return FunctionCallback.builder()
                .function("getWeather", tool)
                .description("""
                        Busca o clima atual (temperatura, umidade, vento, condição) de qualquer cidade.
                        Use quando o usuário perguntar sobre tempo, clima, temperatura ou condições
                        meteorológicas em qualquer lugar do mundo.
                        """)
                .inputType(WeatherTool.Request.class)
                .build();
    }

    @Bean
    public FunctionCallback calculatorToolCallback(CalculatorTool tool) {
        return FunctionCallback.builder()
                .function("calculate", tool)
                .description("""
                        Realiza cálculos matemáticos precisos: soma, subtração, multiplicação,
                        divisão, potência, raiz quadrada, módulo e porcentagem.
                        Use para QUALQUER cálculo numérico — LLMs erram contas!
                        """)
                .inputType(CalculatorTool.Request.class)
                .build();
    }

    @Bean
    public FunctionCallback dateTimeToolCallback(DateTimeTool tool) {
        return FunctionCallback.builder()
                .function("getDateTime", tool)
                .description("""
                        Fornece data e hora atual, calcula diferença entre datas, verifica
                        dia da semana e se um dia é útil. SEMPRE use esta tool quando precisar
                        da data ou hora atual — o modelo não tem acesso ao relógio do sistema.
                        """)
                .inputType(DateTimeTool.Request.class)
                .build();
    }

    @Bean
    public FunctionCallback currencyToolCallback(CurrencyTool tool) {
        return FunctionCallback.builder()
                .function("convertCurrency", tool)
                .description("""
                        Converte valores entre moedas com taxas de câmbio em tempo real.
                        Suporta USD, BRL, EUR, GBP, JPY, ARS e outras moedas ISO 4217.
                        Use quando o usuário pedir conversão de moeda ou cotação atual.
                        """)
                .inputType(CurrencyTool.Request.class)
                .build();
    }
}
