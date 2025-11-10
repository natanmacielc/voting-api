# Voting API — README

Projeto de exemplo para gestão de **pautas**, **sessões de votação** e **votos**, com **exposição REST** (Spring Boot) e **integração Kafka** para publicar o resultado ao encerrar a sessão. Inclui **testes unitários** e um **teste de performance** automatizado.

---

## Sumário

- [Arquitetura & Stack](#arquitetura--stack)
- [Endpoints](#endpoints)
- [Mensageria (Kafka)](#mensageria-kafka)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Como executar](#como-executar)
- [Testes unitários](#testes-unitários)
- [Testes de performance](#testes-de-performance)

---

## Arquitetura & Stack

- **Spring Boot 3** (REST, validação, configuração)
- **JUnit 5 + MockMvc** (testes unitários e integrados)
- **Apache Kafka** (producer/consumer)
- **Lombok**
- **Jackson** (JSON, datas `jsr310`)
- **Maven**

**Camadas**:
- `presentation` — controllers/resources e handlers de exceção
- `application` — casos de uso e mapeadores
- `domain` — modelos e regras de negócio
- `infrastructure` — repositórios, config Kafka, mensageria

---

## Endpoints

**Base:** `/v1/voting`

- `POST /v1/voting`  
  Cria **pauta**. `AgendaRequestDTO -> AgendaResponseDTO`

- `POST /v1/voting/{agendaId}/session`  
  Cria **sessão** para a pauta. `SessionRequestDTO? -> SessionResponseDTO`

- `PATCH /v1/voting/{agendaId}/session/{sessionId}`  
  **Encerra** a sessão e publica resultado no Kafka. `-> FinishResponseDTO`

- `POST /v1/voting/{agendaId}/session/{sessionId}/vote`  
  Registra **voto**. `VoteRequestDTO -> VoteResponseDTO`

---

## Mensageria (Kafka)

- **Producer:** `VotingResultProducer` publica o `FinishResponseDTO` em JSON no tópico configurado.
- **Consumer:** `VotingResultConsumer` lê mensagens em **lote** (batch) com **ack manual** (factory `kafkaBatchManualAckFactory`) e registra em log.
- **Config:** `KafkaConfiguration` declara o tópico e o container factory batch com `AckMode.MANUAL_IMMEDIATE`.

---

## Pré-requisitos

- **JDK** 21+ (recomendado 21/25)
- **Maven** 3.9+
- **Docker**

Verifique:
```bash
java -version
mvn -v
docker -v
```

---

## Configuração

Defina via `application.yml` ou variáveis de ambiente:
- `spring.kafka.bootstrap-servers` — brokers Kafka (ex.: localhost:9092)
- `spring.kafka.consumer.group-id` — grupo do consumer (ex.: voting-group)
- `spring.application.topic` — tópico de resultados (ex.: voting.results)

---

## Como executar

### Subir Dependências e Executar a Aplicação
```bash
docker compose up -d
```

## Testes unitários

Os testes ficam em `src/test/java`.

### Executar **todos**
```bash
mvn test
```

## Testes de performance

O projeto inclui um teste de performance que exercita o fluxo de **votos concorrentes** usando **MockMvc**, medindo **latências (p95/p99)**, **throughput** e **taxa de erro**, com **limiares pré-definidos**.

### Execução simplificada (script)
1. Permissão:
   ```bash
   chmod +x performance_tests.sh
   sh performance_tests.sh
   ```
Saída esperada (exemplo):
perf: n=4000 ok=3988 fail=12 failRate=0.003 p95=240ms p99=520ms tps=65.3