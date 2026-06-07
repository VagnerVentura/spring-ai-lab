package com.portfolio.aiintro.tools;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.function.Function;

/**
 * DateTimeTool — data e hora em tempo real.
 *
 * LLMs não têm acesso ao relógio do sistema: a data de corte
 * do treinamento ficou no passado. Esta tool resolve isso.
 *
 * Operações: now, diff (dias entre datas), add_days, day_of_week, is_business_day
 *
 * Teste: "Quantos dias faltam para o Natal?"
 */
@Component
public class DateTimeTool implements Function<DateTimeTool.Request, DateTimeTool.Response> {

    private static final Logger log = LoggerFactory.getLogger(DateTimeTool.class);

    private static final DateTimeFormatter BR  = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter BRT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public record Request(
            @JsonProperty(required = true)
            @JsonPropertyDescription(
                "Operação: 'now' (data/hora atual), 'diff' (dias entre dateA e dateB), " +
                "'add_days' (dateA + N dias), 'day_of_week' (dia da semana de dateA), " +
                "'is_business_day' (se dateA é dia útil)"
            )
            String operation,

            @JsonProperty(required = false)
            @JsonPropertyDescription("Timezone. Ex: 'America/Sao_Paulo', 'UTC', 'Europe/London'. Padrão: America/Sao_Paulo")
            String timezone,

            @JsonProperty(required = false)
            @JsonPropertyDescription("Data A no formato dd/MM/yyyy. Ex: '25/12/2024'")
            String dateA,

            @JsonProperty(required = false)
            @JsonPropertyDescription("Data B no formato dd/MM/yyyy. Usada em 'diff'.")
            String dateB,

            @JsonProperty(required = false)
            @JsonPropertyDescription("Número de dias para somar (positivo) ou subtrair (negativo). Usado em 'add_days'.")
            Integer days
    ) {}

    public record Response(
            String operation,
            String result,
            Long numericResult,
            boolean success,
            String error
    ) {}

    @Override
    public Response apply(Request req) {
        log.info("📅 DateTimeTool → {} | dateA={} | dateB={} | days={}", req.operation(), req.dateA(), req.dateB(), req.days());
        try {
            return switch (req.operation().toLowerCase()) {
                case "now"             -> now(req);
                case "diff"            -> diff(req);
                case "add_days"        -> addDays(req);
                case "day_of_week"     -> dayOfWeek(req);
                case "is_business_day" -> isBusinessDay(req);
                default -> err("Operação desconhecida: " + req.operation());
            };
        } catch (Exception e) {
            log.error("❌ DateTimeTool falhou: {}", e.getMessage());
            return err("Erro: " + e.getMessage());
        }
    }

    private Response now(Request req) {
        String tz  = req.timezone() != null ? req.timezone() : "America/Sao_Paulo";
        var now    = ZonedDateTime.now(ZoneId.of(tz));
        String day = now.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        String res = cap(day) + ", " + now.format(BRT) + " (" + tz + ")";
        return ok("now", res, now.toEpochSecond());
    }

    private Response diff(Request req) {
        if (req.dateA() == null || req.dateB() == null) return err("diff requer dateA e dateB");
        var a    = LocalDate.parse(req.dateA(), BR);
        var b    = LocalDate.parse(req.dateB(), BR);
        long d   = ChronoUnit.DAYS.between(a, b);
        String r = Math.abs(d) + " dias entre " + req.dateA() + " e " + req.dateB();
        return ok("diff", r, d);
    }

    private Response addDays(Request req) {
        if (req.dateA() == null || req.days() == null) return err("add_days requer dateA e days");
        var result = LocalDate.parse(req.dateA(), BR).plusDays(req.days());
        String dow = result.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        return ok("add_days", result.format(BR) + " (" + cap(dow) + ")", (long) req.days());
    }

    private Response dayOfWeek(Request req) {
        if (req.dateA() == null) return err("day_of_week requer dateA");
        var d   = LocalDate.parse(req.dateA(), BR);
        String dow = d.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        return ok("day_of_week", cap(dow), (long) d.getDayOfWeek().getValue());
    }

    private Response isBusinessDay(Request req) {
        if (req.dateA() == null) return err("is_business_day requer dateA");
        var d  = LocalDate.parse(req.dateA(), BR);
        boolean biz = d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY;
        return ok("is_business_day", req.dateA() + (biz ? " é dia útil" : " NÃO é dia útil (fim de semana)"), biz ? 1L : 0L);
    }

    private Response ok(String op, String result, Long num) { return new Response(op, result, num, true, null); }
    private Response err(String msg) { return new Response(null, null, null, false, msg); }
    private String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }
}
