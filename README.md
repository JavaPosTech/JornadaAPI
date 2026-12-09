<div align="center"> <br>
  <img align="center" alt="jornadaapi-spring" height="150" width="150" src="https://cdn.jsdelivr.net/gh/devicons/devicon@latest/icons/spring/spring-original.svg" />
</div>

<br>

<div align="center">
  Microsserviço do Zelo, projeto do Hackathon da Fase 5 da Pós-Graduação em Arquitetura e Desenvolvimento em Java da FIAP (turma 12ADJT). A JornadaAPI é o coração do Zelo: abre a jornada de cuidado de cada paciente com um achado crítico, conta os prazos das Leis dos 30 e dos 60 dias e avisa antes que eles vençam.
</div>

<br> <br>

## 🚀 Ferramentas Utilizadas

* 🌶️ Lombok

* 📜 Log4j2

* 📊 JaCoCo

* 🛫 Flyway

* ☕️ Java 21

* 🧪 JUnit 5

* 🔧 Gradle 9.8.0

* 🐘 PostgreSQL 18

* 🐳 Docker Compose

* 🟢 Spring Boot 4.1.1

* 📘 Swagger (springdoc 3.1.0)

<br>

## 🎯 Objetivo

O Zelo acompanha cada paciente do SUS desde o exame alterado até o início do tratamento do câncer, contando os prazos da Lei dos 30 dias e da Lei dos 60 dias. A JornadaAPI recebe da [LaudoAPI](https://github.com/JavaPosTech/LaudoAPI) os achados que exigem ação e cuida de cada paciente até o tratamento começar.

* **Abre** a jornada de cuidado quando chega um achado crítico, na UBS de referência da paciente

* **Controla** as etapas e as mudanças de estado da jornada, até o início do tratamento ou o descarte do câncer

* **Conta** os relógios da meta da UBS, da Lei dos 30 dias, da Lei dos 60 dias e das metas de protocolo

* **Emite** alertas que sobem de nível com 50%, 75%, 90% e 100% do prazo consumido

* **Monta** a fila priorizada do navegador, com o motivo de cada posição em texto

<br>

## 📌 Status do Projeto

Este repositório está na base, criada a partir da LaudoAPI como primeira parte do **ZEL-16**: Gradle, Docker Compose, CI, log4j2, conexão com o banco, Swagger, tratamento de erros e as classes base dos testes. As tabelas, o domínio e os endpoints chegam com as tarefas do plano de trabalho:

| Etapa | Tarefas | Resultado |
|---|---|---|
| 1. Base e abertura da jornada | ZEL-16 a ZEL-20 | Um achado crítico publicado pela LaudoAPI vira uma jornada que pode ser consultada e atualizada pela API |
| 2. Relógios e alertas | ZEL-21 a ZEL-25 | Os prazos legais correm sozinhos, e os alertas sobem de nível antes do vencimento e chegam ao Kafka |
| 3. Fila priorizada e fechamento | ZEL-26 a ZEL-30 | O navegador recebe a fila ordenada por risco, com os motivos explicados, e a jornada da Maria roda inteira pela API |

<br>

## 🔎 Como Funciona

O Zelo é formado por cinco microsserviços que conversam por eventos no Apache Kafka. A JornadaAPI fica no meio do fluxo:

```
LaudoAPI ──► Kafka (achados.classificados) ──► JornadaAPI ──┬──► Kafka (jornadas.eventos) ──► IndicadorAPI
                                               (jornada,     │
                                                relógios     └──► Kafka (alertas.prazos) ───► AlertaAPI
                                                e fila)
```

| Comunicação | Com quem | Como |
|---|---|---|
| 📥 **Entrada** | LaudoAPI | Eventos `AchadoCritico` e `DiagnosticoConfirmado` no tópico `achados.classificados` |
| 📥 **Entrada** | Profissionais da UBS e navegadores, pela GatewayAPI | Rotas de jornadas, pendências e fila, com o token JWT |
| 📤 **Saída** | IndicadorAPI | Eventos da jornada no tópico `jornadas.eventos` |
| 📤 **Saída** | AlertaAPI | Alertas com nível e destinatários no tópico `alertas.prazos` |

A JornadaAPI usa o mesmo Kafka da LaudoAPI (container `zelo-kafka`), por isso o Docker Compose deste repositório sobe só o PostgreSQL.

<br>

## ⚙️ Pré-requisitos

* JDK 21 instalada

* Docker com Docker Compose

* A [LaudoAPI](https://github.com/JavaPosTech/LaudoAPI) rodando com `docker compose up -d`, para ter o Kafka do Zelo a partir das tarefas de mensageria

<br>

## 🔐 Variáveis de Ambiente

Copie o `.env.example` para `.env` antes de subir o Docker Compose. A API usa os mesmos valores como padrão, então roda sem configuração extra na máquina local.

| Variável | Descrição |
|---|---|
| `DATABASE_IP` | Endereço do PostgreSQL visto pela API (`localhost` fora do Docker) |
| `DATABASE_PORT` | Porta do PostgreSQL publicada pelo Docker Compose (`8751`) |
| `DATABASE_NAME` | Banco da API (`jornadaapi`). O banco de testes, `jornadaapi_test`, é criado junto |
| `DATABASE_USER` | Usuário do PostgreSQL |
| `DATABASE_PASSWORD` | Senha do PostgreSQL |

<br>

## ▶️ Como Executar

```bash
# Cria o arquivo de variáveis a partir do exemplo
cp .env.example .env

# Sobe o PostgreSQL
docker compose up -d

# Roda a API no perfil de desenvolvimento (porta 9102)
./gradlew bootRun --args="--spring.profiles.active=dev"
```

Com a API rodando, o Swagger fica em http://localhost:9102/swagger-ui/index.html e a saúde da API em http://localhost:9102/actuator/health.

<br>

## 🧪 Testes e Build

Os testes sobem o contexto completo do Spring contra o PostgreSQL do Docker Compose, no banco `jornadaapi_test`, e desfazem cada alteração no fim. As classes base (`AbstractTest`, `AbstractControllerTest` e `TestDataBaseConfig`) já estão prontas, e o `JornadaAPIApplicationTest` confere que a API sobe e responde no `/actuator/health`.

```bash
# Roda os testes e gera o relatório do JaCoCo
./gradlew test

# Gera o build completo, com testes
./gradlew build
```

<br>

## 🐳 Docker

| Serviço | Porta | Para que serve |
|---|---|---|
| 🐘 **postgres** | 8751 | Banco da JornadaAPI, no schema `jornada` |
| 🧭 **jornadaapi** | 9102 | A API empacotada, só com o perfil `api` |

```bash
# Constrói a imagem e sobe a API junto com o PostgreSQL
docker compose --profile api up -d --build

# Para tudo
docker compose --profile api down
```

<br>

## 🤖 Integração Contínua

| Workflow | Gatilho | O que faz |
|---|---|---|
| `workflow.yml` | Pull Request e push na `main` | Sobe um PostgreSQL, roda `./gradlew build` e falha se algum teste quebrar |

<br>

## 🔌 API

Endpoints previstos no plano de trabalho, com a tarefa que entrega cada um:

| Método | Rota | O que faz | Tarefa |
|---|---|---|---|
| `GET` | `/v1/jornadas/{id}` | Linha do tempo da jornada, com etapas, relógios e alertas | ZEL-19 |
| `GET` | `/v1/unidades/{cnes}/pendencias` | Jornadas paradas na UBS, com prazo e próxima ação | ZEL-19 |
| `GET` | `/v1/navegacao/fila` | Fila priorizada do território, com os motivos de cada posição | ZEL-27 |
| `POST` | `/v1/jornadas` | Abre uma jornada por suspeita clínica registrada na consulta | ZEL-16 |
| `POST` | `/v1/jornadas/{id}/eventos` | Registra conduta, agendamento, realização, laudo ou início do tratamento | ZEL-20 |
| `POST` | `/v1/demo/relogio/avancar` | Só no perfil de demonstração: avança o relógio em dias | ZEL-25 |

<br>

## 🏛️ Arquitetura

A API segue a Clean Architecture no mesmo padrão da LaudoAPI e do projeto da Fase 2. O `core` guarda as regras de negócio em Java puro, e a `infra` guarda tudo o que depende de framework.

* **core/domain:** entidades de domínio com as validações de negócio

* **core/usecase:** um caso de uso por ação, com o método `executar`

* **core/gateway:** interfaces que o caso de uso usa para buscar e gravar dados

* **core/controller:** fachada que reúne os casos de uso de um recurso

* **infra/controller:** controllers REST, requests com Bean Validation e Swagger

* **infra/adapter:** entidades JPA, repositórios, implementação dos gateways e mappers

* **infra/config:** criação dos casos de uso como beans, banco e Swagger

Para um endpoint novo, siga o `POST /v1/laudos` da LaudoAPI como modelo e o passo a passo do [README dela](https://github.com/JavaPosTech/LaudoAPI#readme).

<br>

## 🗺️ Plano de Trabalho

O arquivo [`Plano de Trabalho - JornadaAPI.pdf`](Plano%20de%20Trabalho%20-%20JornadaAPI.pdf) traz as três etapas da API, as cinco tarefas de cada etapa, quem faz cada uma e o critério para considerar a etapa concluída.

<br>

## 📁 Estrutura

```
src/main/java/br/com/fiap/jornadaapi
├── JornadaAPIApplication.java   # Classe de inicialização
└── infra
    ├── config                   # Banco e Swagger
    └── handler                  # Tratamento global de erros
```

Os pacotes do `core` e os demais da `infra` são criados pelas tarefas, no mesmo padrão da LaudoAPI.
