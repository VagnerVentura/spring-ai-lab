# feat/05 — Tool Calling (Function Calling)

> Branch anterior: `feat/04-rag-documentos` → **este branch**: `feat/05-tool-calling`

---

## 🔧 O que é Tool Calling?

Tool Calling permite que o LLM **decida autonomamente** quais funções Java chamar,
com quais argumentos — para responder com dados reais e precisos.

O modelo não executa código. Ele **raciocina** sobre quais tools usar
e o Spring AI cuida da execução.

```
Usuário: "Clima em SP e converta 100 USD para BRL?"
   ↓
LLM analisa as tools e decide:
   ├─ getWeather("São Paulo")         → 28°C, nublado
   └─ convertCurrency(USD,BRL,100)   → R$ 497,32
   ↓
LLM combina e responde em linguagem natural
```

---

## 🛠️ Tools implementadas

| Tool             | Classe              | API externa              |
|-----------------|---------------------|--------------------------|
| `getWeather`    | `WeatherTool.java`  | wttr.in (gratuita)       |
| `calculate`     | `CalculatorTool.java` | Lógica local Java      |
| `getDateTime`   | `DateTimeTool.java` | Relógio do servidor      |
| `convertCurrency` | `CurrencyTool.java` | open.er-api.com (gratuita) |

> Todas as APIs externas são **gratuitas e sem API key**.

---

## 📁 Arquivos novos neste branch

| Arquivo | Função |
|---|---|
| `tools/WeatherTool.java` | Tool de clima (wttr.in) |
| `tools/CalculatorTool.java` | Cálculos matemáticos precisos |
| `tools/DateTimeTool.java` | Data/hora em tempo real |
| `tools/CurrencyTool.java` | Conversão de moedas (open.er-api.com) |
| `config/ToolConfig.java` | Registra as tools com descrições para o LLM |
| `agent/AgentService.java` | Orquestra o loop de tool calling |
| `controller/AgentController.java` | Endpoints /agent/chat, /tools, /examples |

---

## ⚠️ Modelo recomendado

Tool calling exige modelo com suporte a function calling:

```bash
# Recomendado — melhor suporte a tools
docker exec -it ollama ollama pull qwen2.5:7b

# Alternativas
docker exec -it ollama ollama pull llama3.1:8b
```

> `qwen2.5:1.5b` tem suporte limitado — pode ignorar as tools.
> Ajuste `spring.ai.ollama.chat.model` no `application.properties`.

---

## 🚀 Como rodar

```bash
# Infraestrutura (mesma do feat/04)
docker compose up -d

# Baixa os modelos
docker exec -it ollama ollama pull qwen2.5:7b
docker exec -it ollama ollama pull nomic-embed-text

# Roda
mvn spring-boot:run
```

---

## 🧪 Testando

```bash
# Single tool - clima
curl -X POST http://localhost:8080/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Qual o clima em São Paulo?","conversationId":"s1"}'

# Single tool - calculadora
curl -X POST http://localhost:8080/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Quanto é raiz quadrada de 225?","conversationId":"s1"}'

# Multi-tool (chama 2 tools numa resposta só!)
curl -X POST http://localhost:8080/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Clima em Londres e converta 100 GBP para BRL","conversationId":"s1"}'

# Catálogo de tools
curl http://localhost:8080/api/agent/tools

# Streaming
curl -N -X POST http://localhost:8080/api/agent/chat/stream \
  -H "Content-Type: application/json" \
  -d '{"message":"Que dia da semana é hoje e quanto é 20% de 850?","conversationId":"s1"}'
```

---

## 💡 Dica de debug

Ative este log no `application.properties` para ver exatamente
qual tool foi chamada, com quais argumentos e qual foi o resultado:

```properties
logging.level.org.springframework.ai.model.function=DEBUG
```

---

## ➡️ Próximo passo

`feat/06-agente-web` — agente que pesquisa na web, lê URLs e gera relatórios Markdown
