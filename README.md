# 🏦 Spring AI Bank Lab

> Um laboratório prático para aprender como grandes instituições financeiras integram Inteligência Artificial Generativa em arquiteturas Java modernas.

![Java](https://img.shields.io/badge/Java-21-red)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green)
![Spring AI](https://img.shields.io/badge/Spring_AI-Latest-brightgreen)
![Azure](https://img.shields.io/badge/Azure-OpenAI-blue)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Event_Driven-orange)
![Postgres](https://img.shields.io/badge/PostgreSQL-pgvector-blue)

---

# 📖 Sobre o projeto

O **Spring AI Bank Lab** é um projeto de estudos criado para simular como aplicações Java modernas integram Inteligência Artificial em arquiteturas corporativas utilizadas por grandes instituições financeiras.

Ao invés de focar apenas em exemplos isolados do Spring AI, este projeto evolui gradualmente para uma arquitetura inspirada em ambientes encontrados em bancos e consultorias.

O objetivo **não é desenvolver um Core Banking**, mas sim compreender como tecnologias modernas trabalham juntas em um ambiente corporativo.

---

# 🎯 Objetivos

Este projeto foi criado para aprender, de forma prática:

- Integração de LLMs com Java
- Spring AI
- IA Generativa aplicada ao mercado financeiro
- Tool Calling
- AI Agents
- Retrieval-Augmented Generation (RAG)
- Arquiteturas orientadas a eventos
- RabbitMQ
- Kafka
- Azure OpenAI
- Azure AI Search
- Microserviços
- Kubernetes
- Observabilidade
- Segurança aplicada à IA

Sempre utilizando exemplos próximos da realidade encontrada em projetos bancários.

---

# 🏗 Filosofia do Projeto

Cada feature representa uma capacidade encontrada em projetos corporativos.

Ao invés de criar um sistema bancário complexo, cada módulo ensina um conceito importante utilizado por grandes empresas.

Exemplos:

✔ Como um chatbot consulta saldo.

✔ Como a IA decide qual serviço chamar.

✔ Como eventos trafegam entre microserviços.

✔ Como documentos internos alimentam um RAG.

✔ Como Azure OpenAI é integrado ao backend Java.

✔ Como aplicações são preparadas para Kubernetes.

---

# 🚀 Roadmap do Projeto

## ✅ Módulo 1 — Fundamentos da IA

Objetivo:

Aprender Spring AI e os conceitos fundamentais de IA Generativa.

### Features

- ✅ F01 Chat
- ✅ F02 Chat Memory
- ✅ F03 Streaming
- ✅ F04 RAG
- ✅ F05 Tool Calling
- ✅ F06 Agents

---

## 🚧 Módulo 2 — Domínio Bancário

Objetivo:

Adicionar um domínio bancário simplificado para que a IA passe a interagir com regras de negócio.

### Features

- ⏳ F07 Domínio Bancário
- ⏳ F08 Assistente Bancário
- ⏳ F09 Assistente Financeiro

Exemplos:

- Consultar saldo
- Consultar limite
- Consultar cartão
- Consultar PIX
- Consultar empréstimos
- Consultar extrato

Utilizando Tool Calling.

---

## 🚧 Módulo 3 — Arquitetura Orientada a Eventos

Objetivo:

Entender como bancos utilizam mensageria.

### Features

- ⏳ RabbitMQ
- ⏳ Producer
- ⏳ Consumer
- ⏳ IA Assíncrona
- ⏳ Retry
- ⏳ Dead Letter Queue

Fluxo esperado:

Cliente

↓

Chat API

↓

RabbitMQ

↓

AI Worker

↓

Azure OpenAI

↓

RabbitMQ

↓

Notification

---

## 🚧 Módulo 4 — Arquitetura

Objetivo:

Evoluir de um monólito modular para uma arquitetura distribuída.

### Features

- ⏳ Separação em módulos
- ⏳ Primeiro microserviço
- ⏳ Account Service

---

## 🚧 Módulo 5 — Azure

Objetivo:

Simular um ambiente encontrado em consultorias.

### Features

- ⏳ Azure OpenAI
- ⏳ Azure AI Search
- ⏳ Azure Key Vault

---

## 🚧 Módulo 6 — Kubernetes

Objetivo:

Preparar a aplicação para produção.

### Features

- ⏳ Docker
- ⏳ Docker Compose
- ⏳ Kubernetes
- ⏳ AKS

---

## 🚧 Módulo 7 — Observabilidade

Objetivo:

Entender como aplicações corporativas são monitoradas.

### Features

- ⏳ Logs estruturados
- ⏳ OpenTelemetry
- ⏳ Prometheus
- ⏳ Grafana

---

## 🚧 Módulo 8 — Segurança

Objetivo:

Aplicar segurança em aplicações com IA.

### Features

- ⏳ JWT
- ⏳ RBAC
- ⏳ Autorização para Tool Calling

---

# 🏦 Arquitetura Final Esperada

```text
                    Cliente

                       │

               Angular / Mobile

                       │

                  API Gateway

                       │

              Spring Boot Chat API

                       │

      ┌────────────────┴───────────────┐

      │                                │

 Banking Services                AI Service

      │                                │

 RabbitMQ / Kafka              Azure OpenAI

      │                                │

 PostgreSQL                 Azure AI Search

      │

 Notification Service
```

---

# 📚 O que este projeto demonstra

Ao final do roadmap o projeto demonstrará conhecimento em:

- Java 21
- Spring Boot
- Spring AI
- Azure OpenAI
- Azure AI Search
- RabbitMQ
- Kafka
- RAG
- AI Agents
- Tool Calling
- Embeddings
- PostgreSQL + pgvector
- Docker
- Kubernetes
- Arquitetura de Microserviços
- Arquitetura Orientada a Eventos
- Observabilidade
- Segurança

---

# 🎯 Público-alvo

Este projeto é destinado a desenvolvedores Java que desejam aprender como IA Generativa é integrada em aplicações corporativas modernas, especialmente em ambientes de instituições financeiras.

---

# 💡 Objetivo Final

Ao concluir este laboratório, o desenvolvedor deverá ser capaz de compreender como uma aplicação Java tradicional evolui para uma plataforma moderna baseada em Inteligência Artificial, utilizando padrões e tecnologias presentes em projetos reais de bancos e consultorias.
