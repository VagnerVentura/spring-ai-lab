package com.portfolio.aiintro.config;

import com.portfolio.aiintro.tools.CalculatorTool;
import com.portfolio.aiintro.tools.CurrencyTool;
import com.portfolio.aiintro.tools.DateTimeTool;
import com.portfolio.aiintro.tools.WeatherTool;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolConfig {

    @Bean
    public FunctionToolCallback weatherToolCallback(WeatherTool tool) {
        return FunctionToolCallback.builder("getWeather", tool::apply)
                .description("""
                        Busca o clima atual (temperatura, umidade, vento, condição) de qualquer cidade.
                        Use quando o usuário perguntar sobre tempo, clima, temperatura ou condições
                        meteorológicas em qualquer lugar do mundo.
                        """)
                .inputType(WeatherTool.Request.class)
                .build();
    }

    @Bean
    public FunctionToolCallback calculatorToolCallback(CalculatorTool tool) {
        return FunctionToolCallback.builder("calculate", tool::apply)
                .description("""
                        Realiza cálculos matemáticos precisos: soma, subtração, multiplicação,
                        divisão, potência, raiz quadrada, módulo e porcentagem.
                        Use para QUALQUER cálculo numérico — LLMs erram contas!
                        """)
                .inputType(CalculatorTool.Request.class)
                .build();
    }

    @Bean
    public FunctionToolCallback dateTimeToolCallback(DateTimeTool tool) {
        return FunctionToolCallback.builder("getDateTime", tool::apply)
                .description("""
                        Fornece data e hora atual, calcula diferença entre datas, verifica
                        dia da semana e se um dia é útil. SEMPRE use esta tool quando precisar
                        da data ou hora atual — o modelo não tem acesso ao relógio do sistema.
                        """)
                .inputType(DateTimeTool.Request.class)
                .build();
    }

    @Bean
    public FunctionToolCallback currencyToolCallback(CurrencyTool tool) {
        return FunctionToolCallback.builder("convertCurrency", tool::apply)
                .description("""
                        Converte valores entre moedas com taxas de câmbio em tempo real.
                        Suporta USD, BRL, EUR, GBP, JPY, ARS e outras moedas ISO 4217.
                        Use quando o usuário pedir conversão de moeda ou cotação atual.
                        """)
                .inputType(CurrencyTool.Request.class)
                .build();
    }
}
