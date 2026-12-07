# Transaction Processing Engine

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-black)
![Docker](https://img.shields.io/badge/Docker-blue)
![Status](https://img.shields.io/badge/Status-Em%20desenvolvimento-yellow)

## 1. Sobre o projeto

O Transaction Processing Engine é um projeto de Engenharia de Software voltado ao processamento de transações em larga escala, com foco em escalabilidade, performance, resiliência, tolerância a falhas, consistência de dados e observabilidade.

A proposta é desenvolver um sistema inicialmente simples e evoluir sua arquitetura progressivamente, aplicando conceitos e boas práticas de engenharia de software para solucionar problemas encontrados em sistemas corporativos de alta demanda.

## 2. Objetivos

- Identificar transações executadas e não executadas.
- Identificar a causa de cada falha.
- Reprocessar transações com segurança.
- Evitar duplicidade de processamento através de idempotência.
- Processar milhares de pedidos.
- Reduzir o tempo de processamento.
- Identificar e solucionar gargalos de performance.
- Monitorar métricas, logs e rastreamento de transações.
- Garantir a consistência dos dados.
- Implementar resiliência e tolerância a falhas.
- Implementar escalabilidade horizontal.
- Comparar diferentes estratégias de processamento.

## 3. Cenário de negócio

Imagine um sistema responsável pelo processamento de pedidos e transações financeiras.

Inicialmente, o sistema recebe 100 transações, porém apenas 60 são executadas com sucesso.

| Resultado | Quantidade | Percentual |
|---|---:|---:|
| Transações recebidas | 100 | 100% |
| Transações executadas | 60 | 60% |
| Transações não executadas | 40 | 40% |

O desafio será identificar o que aconteceu com as 40 transações restantes, registrar suas respectivas falhas e implementar mecanismos de recuperação.

### Possíveis causas de falhas simuladas

| Causa | Quantidade |
|---|---:|
| Timeout | 15 |
| Indisponibilidade de serviço externo | 10 |
| Erro de validação | 8 |
| Falha de banco de dados | 5 |
| Transação duplicada | 2 |
| Total | 40 |

O sistema deverá distinguir falhas temporárias de falhas definitivas, permitindo o reprocessamento seguro das transações recuperáveis.

## 4. Desafio de escalabilidade

Inicialmente, o sistema processa uma pequena quantidade de pedidos. Com o crescimento do negócio, o volume de requisições aumenta significativamente.

| Cenário | Quantidade de pedidos |
|---|---:|
| Sistema inicial | 50 |
| Pequena demanda | 100 |
| Demanda intermediária | 1.000 |
| Alta demanda | 10.000 |
| Teste de estresse | 100.000 |

O sistema deverá evoluir para suportar o crescimento da demanda sem comprometer a estabilidade, a integridade dos dados e o desempenho.

As melhorias serão orientadas por testes de carga, métricas e identificação de gargalos.

## 5. Stack tecnológica planejada

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot | Framework backend |
| Spring Web | APIs REST |
| Spring Data JPA | Persistência |
| PostgreSQL | Banco de dados |
| Flyway | Versionamento do banco de dados |
| Apache Kafka | Mensageria assíncrona |
| Virtual Threads | Processamento concorrente |
| Resilience4j | Resiliência e tolerância a falhas |
| HikariCP | Pool de conexões |
| Docker | Containerização |
| Docker Compose | Infraestrutura local |
| Spring Boot Actuator | Monitoramento |
| Prometheus | Coleta de métricas |
| Grafana | Dashboards |
| OpenTelemetry | Rastreamento distribuído |
| Swagger / OpenAPI | Documentação das APIs |
| JUnit 5 | Testes unitários |
| Mockito | Testes com mocks |
| Testcontainers | Testes de integração |
| k6 | Testes de carga e performance |
| Maven | Gerenciamento de dependências |
| GitHub Actions | CI/CD |

## 6. Arquitetura inicial

A primeira versão utilizará uma arquitetura monolítica modular com processamento síncrono.

Essa implementação permitirá estabelecer uma referência inicial de desempenho e identificar os primeiros gargalos.

```mermaid
flowchart TD
    A[Cliente] --> B[API REST]
    B --> C[Order Service]
    C --> D[Transaction Processor]
    D --> E[Payment Simulator]
    D --> F[(PostgreSQL)]
    D --> G[Auditoria de transações]
```

## 7. Arquitetura final planejada

A arquitetura será evoluída para processamento assíncrono, orientado a eventos, utilizando mensageria e múltiplos consumidores.

```mermaid
flowchart TD
    A[Cliente] --> B[API REST]
    B --> C[Order Service]
    C --> D[(PostgreSQL + Outbox)]
    D --> E[Outbox Publisher]
    E --> F[Apache Kafka]
    F --> G[Worker 1]
    F --> H[Worker 2]
    F --> I[Worker N]
    G --> J[Transaction Processor]
    H --> J
    I --> J
    J --> K[Payment Simulator]
    J --> L[Retry Topics]
    L --> F
    J --> M[Dead Letter Topic]
    J --> D
    J -.-> N[Prometheus]
    N --> O[Grafana]
```

## 8. Arquitetura de software

O projeto utilizará conceitos de arquitetura hexagonal, separando as regras de negócio dos detalhes de infraestrutura.

### Estrutura planejada

```text
com.engineering.transaction
|
+-- domain
|   +-- model
|   +-- exception
|   +-- service
|
+-- application
|   +-- usecase
|   +-- port
|       +-- in
|       +-- out
|
+-- adapter
|   +-- in
|   |   +-- controller
|   |   +-- consumer
|   +-- out
|       +-- persistence
|       +-- messaging
|       +-- integration
|
+-- infrastructure
    +-- configuration
    +-- observability
```

## 9. Ciclo de vida das transações

| Status | Descrição |
|---|---|
| PENDING | Aguardando processamento |
| PROCESSING | Em processamento |
| SUCCESS | Processada com sucesso |
| FAILED | Falha durante o processamento |
| RETRYING | Aguardando nova tentativa |
| DEAD_LETTER | Tentativas automáticas esgotadas |
| CANCELLED | Transação cancelada |

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> PROCESSING
    PENDING --> CANCELLED
    PROCESSING --> SUCCESS
    PROCESSING --> FAILED
    FAILED --> RETRYING
    FAILED --> DEAD_LETTER
    RETRYING --> PROCESSING
    SUCCESS --> [*]
    CANCELLED --> [*]
```

## 10. Tratamento de falhas e auditoria

Cada transação deverá possuir informações suficientes para permitir sua rastreabilidade e identificar possíveis falhas.

### Informações registradas

- Identificador da transação.
- Identificador do pedido.
- Correlation ID.
- Status da transação.
- Código do erro.
- Mensagem de erro.
- Quantidade de tentativas.
- Data e hora de criação.
- Data e hora de processamento.
- Tempo de execução.
- Data da próxima tentativa.
- Histórico de processamento.

### Estratégias de tratamento de falhas

- Exception Handling.
- Global Exception Handler.
- Retry.
- Exponential Backoff.
- Timeout.
- Circuit Breaker.
- Bulkhead.
- Dead Letter Queue.
- Idempotência.
- Transactional Outbox.
- Reconciliação de transações.

Falhas temporárias poderão ser reprocessadas automaticamente.

Falhas definitivas deverão ser registradas e encaminhadas para análise.

Em situações de timeout com resultado desconhecido, o sistema deverá verificar se a operação foi efetivada antes de realizar uma nova tentativa, evitando cobranças duplicadas.

## 11. Estratégias de performance

Serão implementadas diferentes estratégias para melhorar o desempenho do sistema.

- Processamento síncrono.
- Processamento assíncrono.
- Processamento concorrente.
- CompletableFuture.
- ExecutorService.
- Virtual Threads do Java 21.
- Thread Pools.
- Batch Processing.
- Apache Kafka.
- Kafka Consumer Groups.
- Particionamento de mensagens.
- Connection Pool.
- Indexação de banco de dados.
- Otimização de consultas SQL.
- Paginação.
- Backpressure.
- Escalabilidade horizontal.
- Balanceamento de carga.

Cada estratégia será avaliada individualmente através de testes de performance.

## 12. Observabilidade

O sistema deverá disponibilizar informações que permitam identificar falhas, gargalos e comportamentos inesperados.

### Métricas monitoradas

- Throughput: transações processadas por segundo.
- Latência média.
- Latência p95.
- Latência p99.
- Taxa de sucesso.
- Taxa de falhas.
- Quantidade de transações pendentes.
- Quantidade de transações reprocessadas.
- Tempo total de processamento.
- Consumo de CPU.
- Consumo de memória.
- Utilização de threads.
- Conexões com o banco de dados.
- Kafka Consumer Lag.

### Ferramentas de observabilidade

- Spring Boot Actuator.
- Micrometer.
- Prometheus.
- Grafana.
- OpenTelemetry.
- Logs estruturados.
- Distributed Tracing.

## 13. APIs REST planejadas

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /api/orders | Criar pedido |
| POST | /api/orders/batch | Criar pedidos em lote |
| GET | /api/orders | Listar pedidos |
| GET | /api/orders/{id} | Consultar pedido |
| GET | /api/transactions | Listar transações |
| GET | /api/transactions/{id} | Consultar transação |
| GET | /api/transactions/failed | Consultar falhas |
| GET | /api/transactions/pending | Consultar pendências |
| POST | /api/transactions/{id}/retry | Solicitar reprocessamento |
| GET | /api/transactions/summary | Resumo das transações |
| GET | /actuator/health | Saúde da aplicação |
| GET | /actuator/prometheus | Métricas da aplicação |

## 14. Testes de carga e performance

Os testes serão realizados utilizando k6, simulando diferentes volumes de requisições.

### Cenários de teste

- 50 pedidos.
- 100 pedidos.
- 1.000 pedidos.
- 10.000 pedidos.
- 100.000 pedidos.

### Comparativo de performance

| Versão | Estratégia | Throughput | Latência p95 | Tempo total |
|---|---|---|---|---|
| V1 | Processamento síncrono | A medir | A medir | A medir |
| V2 | Processamento assíncrono | A medir | A medir | A medir |
| V3 | Virtual Threads | A medir | A medir | A medir |
| V4 | Kafka e Workers | A medir | A medir | A medir |
| V5 | Resiliência e otimizações | A medir | A medir | A medir |
| V6 | Escalabilidade horizontal | A medir | A medir | A medir |

Os resultados serão documentados com dados reais obtidos durante os testes, utilizando condições equivalentes de infraestrutura e carga.

O objetivo será comprovar os ganhos de performance e identificar os impactos de cada decisão arquitetural.

## 15. Conceitos de engenharia de software

- SOLID.
- Clean Code.
- Clean Architecture.
- Hexagonal Architecture.
- Design Patterns.
- Domain-Driven Design.
- Event-Driven Architecture.
- Distributed Systems.
- Fault Tolerance.
- High Availability.
- Horizontal Scaling.
- Vertical Scaling.
- Observability.
- Performance Engineering.
- Transaction Management.
- Eventual Consistency.
- Idempotency.
- Transactional Outbox Pattern.
- Test-Driven Development.
- Continuous Integration.
- Continuous Delivery.

## 16. Roadmap de desenvolvimento

### Fase 1 - Estrutura inicial

- [x] Definição do projeto.
- [x] Criação do repositório GitHub.
- [x] Criação do projeto Spring Boot.
- [ ] Configuração do Docker.
- [ ] Configuração do PostgreSQL.
- [ ] Configuração do Flyway.
- [ ] Implementação da arquitetura hexagonal.
- [ ] Modelagem do banco de dados.

### Fase 2 - Processamento de transações

- [ ] Cadastro de pedidos.
- [ ] Cadastro de transações.
- [ ] Processamento síncrono.
- [ ] Simulação de falhas.
- [ ] Tratamento de exceções.
- [ ] Auditoria de transações.
- [ ] Consulta de transações não executadas.
- [ ] Reconciliação de transações.

### Fase 3 - Performance e concorrência

- [ ] Testes de carga iniciais.
- [ ] Identificação de gargalos.
- [ ] Processamento assíncrono.
- [ ] Implementação de CompletableFuture.
- [ ] Implementação de Virtual Threads.
- [ ] Processamento em lote.
- [ ] Comparação de performance.

### Fase 4 - Mensageria e sistemas distribuídos

- [ ] Integração com Apache Kafka.
- [ ] Implementação de produtores.
- [ ] Implementação de consumidores.
- [ ] Kafka Consumer Groups.
- [ ] Particionamento de mensagens.
- [ ] Implementação de Transactional Outbox.
- [ ] Implementação de idempotência.

### Fase 5 - Resiliência

- [ ] Implementação de Retry.
- [ ] Implementação de Exponential Backoff.
- [ ] Implementação de Timeout.
- [ ] Implementação de Circuit Breaker.
- [ ] Implementação de Bulkhead.
- [ ] Implementação de Dead Letter Queue.
- [ ] Reprocessamento seguro de transações.

### Fase 6 - Observabilidade

- [ ] Configuração do Spring Boot Actuator.
- [ ] Integração com Prometheus.
- [ ] Integração com Grafana.
- [ ] Implementação de logs estruturados.
- [ ] Implementação de Distributed Tracing.
- [ ] Criação de dashboards.

### Fase 7 - Escalabilidade e qualidade

- [ ] Otimização de consultas SQL.
- [ ] Implementação de índices.
- [ ] Otimização do Connection Pool.
- [ ] Escalabilidade horizontal.
- [ ] Testes unitários.
- [ ] Testes de integração.
- [ ] Testes de estresse.
- [ ] Pipeline CI/CD.
- [ ] Comparativo final de performance.
- [ ] Documentação dos resultados.

## 17. Resultados esperados

- Rastreabilidade das transações recebidas.
- Identificação das causas de falhas.
- Recuperação automática de falhas temporárias.
- Prevenção de processamento duplicado.
- Redução do tempo de processamento.
- Aumento do throughput.
- Redução de gargalos.
- Maior disponibilidade e estabilidade.
- Capacidade de processamento em larga escala.
- Evolução arquitetural baseada em métricas.

## 18. Status do projeto

Projeto em desenvolvimento.
## 🚀 Funcionalidades implementadas

- Arquitetura Hexagonal (Ports and Adapters).
- API REST com Java 21 e Spring Boot.
- Persistência com PostgreSQL, Spring Data JPA e Flyway.
- Processamento síncrono, concorrente e assíncrono.
- Processamento concorrente com Virtual Threads e Semaphore.
- Mensageria com Apache Kafka (Producer e Consumer).
- Retry manual e automático de falhas recuperáveis.
- Dead Letter Topic (DLT) para falhas definitivas.
- Idempotência e controle de concorrência com Pessimistic Lock.
- Histórico de tentativas e classificação de falhas.
- Observabilidade com Actuator, Micrometer e Prometheus.
- Infraestrutura local com Docker Compose.

## 📊 Resultados de desempenho

### Processamento sequencial vs. Virtual Threads

| Indicador | Sequencial | Concorrente |
|---|---:|---:|
| Transações | 100 | 100 |
| Tempo total | 13,543 s | 1,273 s |
| Throughput | 7,38 tx/s | 78,55 tx/s |

**Resultados:**

- Ganho de desempenho de aproximadamente **10,64x**.
- Redução de **90,6%** no tempo de processamento.

### Processamento em grandes volumes

| Transações | Tempo total | Throughput |
|---:|---:|---:|
| 100 | 1,273 s | 78,55 tx/s |
| 1.000 | 10,959 s | 91,25 tx/s |
| 10.000 | 109,234 s | 91,55 tx/s |

O processamento de 10.000 transações foi realizado
em dez lotes consecutivos de 1.000 transações.

## 📨 Processamento assíncrono com Kafka

```mermaid
flowchart LR
    API[REST API] --> P[Producer]
    P --> K[Apache Kafka]
    K --> C[Consumer]
    C --> E[Transaction Engine]
    E --> S[SUCCESS]
    E --> R[Retry]
    R --> E
    E --> D[DEAD_LETTER]
    D --> DLT[Dead Letter Topic]
    E --> DB[(PostgreSQL)]
```

### Resultado do retry automático

| Indicador | Resultado |
|---|---:|
| Transações processadas | 100 |
| Sucesso na primeira tentativa | 60 |
| Recuperadas pelo retry | 10 |
| Total de sucessos | 70 |
| Falhas definitivas | 30 |
| Total de tentativas | 110 |

```mermaid
pie showData
    title Resultado do processamento Kafka
    "Sucesso inicial" : 60
    "Recuperadas pelo retry" : 10
    "Falhas definitivas" : 30
```

O retry automático elevou a taxa de sucesso de
**60% para 70%**, preservando a segurança das operações
que não podem ser reprocessadas automaticamente.

As 30 falhas definitivas foram registradas no PostgreSQL,
com offsets finais do DLT compatíveis com esse resultado.

## 🛡️ Idempotência e resiliência

Em um teste com 10 requisições concorrentes tentando
processar a mesma transação:

- 1 requisição retornou HTTP 200.
- 9 requisições retornaram HTTP 409.
- Apenas 1 tentativa foi registrada no banco.

O controle de estado e o bloqueio pessimista impediram
o processamento concorrente duplicado nesse cenário.

## ⚙️ Executando o projeto

### Pré-requisitos

- Java 21
- Docker e Docker Compose
- Git

```bash
git clone https://github.com/edufulldev/transaction-processing-engine.git

cd transaction-processing-engine
```

Crie um arquivo `.env` na raiz do projeto:

```properties
POSTGRES_DB=transaction_db
POSTGRES_USER=transaction_user
POSTGRES_PASSWORD=change_me
```

Inicie a infraestrutura e a aplicação:

```bash
docker compose up -d

./mvnw spring-boot:run
```

| Serviço | Endereço |
|---|---|
| REST API | http://localhost:8090 |
| PostgreSQL | localhost:5438 |
| Apache Kafka | localhost:9095 |
| Kafka UI | http://localhost:8086 |
| Health Check | http://localhost:8090/actuator/health |
| Métricas | http://localhost:8090/actuator/prometheus |

## 📌 Status do projeto

**Escopo funcional concluído.**

Os resultados foram obtidos em ambiente local,
com latência artificial e falhas simuladas.

### Melhorias futuras

- Ampliação dos testes unitários e de integração.
- Testes de carga com k6.
- Transactional Outbox.
- Circuit Breaker.
- Reconciliação de transações interrompidas.
- Distributed Tracing.
- Kubernetes e escalabilidade horizontal.

O projeto não garante exactly-once processing de ponta
a ponta e não representa uma solução pronta para produção.
