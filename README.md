# Wealth Mock MCP Servers

A mock wealth management backend built with Spring Boot and [Spring AI](https://docs.spring.io/spring-ai/reference/), exposing the same domain functionality twice:

- as conventional **REST APIs** (`/api/**`) for a bundled demo web UI, and
- as **MCP (Model Context Protocol)** tool servers (`/mcp/**`) for use by LLM agents.

It runs entirely in-memory (H2) with data seeded on startup, so it's meant for demos, integration testing, and agent development rather than production use.

## Features

- **Products** — a curated catalogue of stocks with summary and detail views.
- **Market data** — real-time-style quotes for a batch of symbols.
- **Portfolio** — customer holdings.
- **Trading** — place, update, and cancel orders; list a customer's orders; check buying power.
- **Financial planning** — a questionnaire template plus CRUD-style management of customer questionnaires.
- A static single-page demo UI (`src/main/resources/static/`) that exercises every REST endpoint.

## Tech stack

- Java 17, Spring Boot 3.5
- Spring AI MCP Server (WebMVC, streamable HTTP transport), Spring AI 1.1.0
- Spring Data JPA + H2 (in-memory)
- Lombok
- JUnit 5 / Spring Boot Test, JaCoCo for coverage

## Getting started

### Prerequisites

- Java 17+
- Maven (or use the included `mvnw` if present, otherwise a local `mvn` install)

### Run

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080` by default. Open that URL in a browser for the demo UI.

### Build & test

```bash
mvn clean verify
```

Runs the full test suite and generates a JaCoCo coverage report at `target/site/jacoco/index.html`.

### Database

An in-memory H2 database (`wealthdb`) is created fresh on each run and seeded with sample stocks, customers, holdings, orders, and questionnaires — see `DataInitializer`. The H2 console is enabled at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:wealthdb`, user `sa`, empty password).

Seeded sample customers: `CUST-001`, `CUST-002`, `CUST-003`. Seeded stock symbols: `AAPL`, `MSFT`, `GOOGL`, `AMZN`, `TSLA`, `JPM`, `V`, `NFLX`, `NVDA`, `BAC`.

## REST API

All endpoints are under `/api`.

| Method | Path | Description |
|---|---|---|
| GET | `/api/stocks` | List the stock catalogue (summary view) |
| GET | `/api/stocks/{symbol}` | Get detailed fundamentals for a stock |
| GET | `/api/market-data?symbols=AAPL,MSFT` | Get quotes for a comma-separated list of symbols |
| GET | `/api/portfolio/{customerNumber}/holdings` | Get a customer's holdings |
| POST | `/api/orders` | Place an order |
| PUT | `/api/orders/{orderId}` | Update an order |
| POST | `/api/orders/{orderId}/cancel` | Cancel an order |
| GET | `/api/orders/customer/{customerNumber}` | List a customer's orders |
| GET | `/api/customers/{customerNumber}/buying-power` | Get a customer's buying power |
| GET | `/api/financial-planning/template` | Get the standard questionnaire template |
| POST | `/api/financial-planning/questionnaires` | Create a questionnaire |
| PUT | `/api/financial-planning/questionnaires/{questionnaireId}` | Update a questionnaire |
| GET | `/api/financial-planning/customers/{customerNumber}/questionnaires` | List a customer's questionnaires |
| GET | `/api/financial-planning/customers/{customerNumber}/questionnaires/{questionnaireId}` | Get a specific questionnaire |

## MCP servers

MCP is served over streamable HTTP, one endpoint per domain, each as an independent MCP server exposing its own tool set:

| Endpoint | Server name | Tools |
|---|---|---|
| `/mcp/products` | `product-mcp-server` | `list_stocks`, `get_stock_detail` |
| `/mcp/market-data` | `market-data-mcp-server` | `get_market_quotes` |
| `/mcp/portfolio` | `portfolio-mcp-server` | `get_holdings` |
| `/mcp/trading` | `trading-mcp-server` | `place_order`, `update_order`, `cancel_order`, `list_customer_orders`, `get_buying_power` |
| `/mcp/financial-planning` | `financial-planning-mcp-server` | `get_financial_template`, `create_financial_questionnaire`, `update_financial_questionnaire`, `list_financial_questionnaires`, `get_financial_questionnaire` |

Point any MCP-compatible client (e.g. an agent framework or `claude mcp add`) at `http://localhost:8080/mcp/<domain>` to connect. Note `spring.ai.mcp.server.enabled` is set to `false` in `application.yml` — the servers here are wired up manually in `McpServerConfiguration` rather than via Spring AI's autoconfiguration, so that config flag doesn't need to be enabled for them to work.

## Project structure

```
src/main/java/.../mock/mcp/
├── controller/   REST controllers
├── mcp/          MCP server configuration and tool definitions
├── service/      Business logic shared by controllers and MCP tools
├── domain/       JPA entities
├── dto/          Request/response payloads
├── repository/   Spring Data repositories
├── exception/    Domain exceptions + REST exception handling
└── config/       Data seeding, CORS
```

Controllers and MCP tools are thin wrappers that both delegate to the same service layer, so REST and MCP stay behaviorally consistent.
