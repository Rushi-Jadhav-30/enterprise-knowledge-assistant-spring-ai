# Enterprise Knowledge Assistant — Spring AI RAG

A retrieval-augmented generation (RAG) service that lets teams ask natural-language questions over internal documents and receive **grounded answers with source citations**, instead of hallucinated responses.

Built with **Java 21, Spring Boot 3.5, Spring AI 1.0, PostgreSQL + pgvector and OpenAI**.

> Status: portfolio / learning project, actively developed. It demonstrates a production-shaped architecture; it is not yet deployed to production.

## Why this project

Enterprise knowledge is scattered across wikis, PDFs, tickets and runbooks. This service shows how a Java backend team can add AI search safely:

- answers are grounded in retrieved document chunks;
- every answer returns the sources it used;
- if nothing relevant is found, the assistant says so instead of guessing;
- model, embedding and retrieval settings are externalised via environment variables.

## Architecture

```mermaid
flowchart LR
    Client -->|POST /api/documents| API[Spring Boot REST API]
    Client -->|POST /api/chat| API
    API --> Ingest[KnowledgeIngestionService]
    API --> Rag[RagChatService]
    Ingest --> Split[TokenTextSplitter<br/>chunking]
    Split --> Embed[Embedding model<br/>text-embedding-3-small]
    Embed --> Store[(PostgreSQL + pgvector<br/>HNSW cosine index)]
    Rag -->|similarity search<br/>top-k + threshold| Store
    Rag -->|grounded prompt + context| LLM[Chat model<br/>gpt-4o-mini]
    LLM --> Rag
    Rag -->|answer + sources| Client
```

### Ingestion flow

1. `POST /api/documents` receives a source name and raw text.
2. `TokenTextSplitter` splits the text into overlapping chunks.
3. Each chunk keeps its `source` metadata, is embedded, and stored in pgvector.

### Query flow

1. `POST /api/chat` receives a question.
2. The question is embedded and matched against pgvector (top-k, similarity threshold).
3. Retrieved chunks are injected into a grounded prompt: *answer only from context, cite sources*.
4. The response contains the answer plus the distinct source names used.

## Tech stack

| Area | Technology |
| --- | --- |
| Language / runtime | Java 21 |
| Framework | Spring Boot 3.5, Spring Web, Validation, Actuator |
| AI | Spring AI 1.0 (`ChatClient`, `VectorStore`, `TokenTextSplitter`) |
| Models | OpenAI `gpt-4o-mini` (chat), `text-embedding-3-small` (embeddings) |
| Vector store | PostgreSQL 16 + pgvector (HNSW, cosine distance) |
| Build / infra | Maven, Docker Compose |

## Project structure

```text
src/main/java/com/rushikesh/knowledge/
├── KnowledgeAssistantApplication.java   # Spring Boot entry point
├── api/
│   └── KnowledgeController.java         # POST /api/documents, POST /api/chat
├── config/
│   ├── ChatClientConfig.java            # Grounded system prompt
│   └── RagProperties.java               # app.rag.top-k / similarity-threshold
└── service/
    ├── KnowledgeIngestionService.java   # Chunk -> embed -> store
    └── RagChatService.java              # Retrieve -> prompt -> answer + sources
src/main/resources/application.yml       # Env-driven configuration
docker-compose.yml                       # Local pgvector database
pom.xml
```

## Getting started

### Prerequisites

- Java 21 and Maven 3.9+
- Docker (for PostgreSQL + pgvector)
- An OpenAI API key

### 1. Start the database

```bash
docker compose up -d
```

### 2. Configure environment

```bash
export OPENAI_API_KEY=sk-...
# Optional overrides
# export DB_URL=jdbc:postgresql://localhost:5432/knowledge
# export DB_USERNAME=knowledge
# export DB_PASSWORD=knowledge
# export CHAT_MODEL=gpt-4o-mini
# export RAG_TOP_K=5
# export RAG_SIMILARITY_THRESHOLD=0.65
```

### 3. Run the application

```bash
mvn spring-boot:run
```

Health check: `GET http://localhost:8080/actuator/health`

## API examples

### Ingest a document

```bash
curl -X POST http://localhost:8080/api/documents \
  -H 'Content-Type: application/json' \
  -d '{
        "source": "leave-policy.md",
        "content": "Employees receive 24 days of annual leave. Leave requests must be submitted at least two weeks in advance."
      }'
```

```json
{ "source": "leave-policy.md", "chunksIndexed": 1 }
```

### Ask a question

```bash
curl -X POST http://localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{ "question": "How many days of annual leave do employees receive?" }'
```

```json
{
  "answer": "Employees receive 24 days of annual leave [leave-policy.md].",
  "sources": ["leave-policy.md"]
}
```

## Design decisions

- **pgvector over a separate vector database** — one datastore to operate, transactional consistency with application data, and a natural fit for teams already running PostgreSQL (including on AWS RDS).
- **Similarity threshold** — weak matches are discarded so the model is not forced to answer from irrelevant context.
- **Source metadata on every chunk** — citations survive chunking, which is essential for trust in enterprise answers.
- **Low temperature (0.2)** — favours factual, repeatable answers over creativity.
- **Externalised configuration** — models and retrieval tuning can change per environment (local, AWS) without code changes.

## Roadmap

- [ ] PDF / DOCX ingestion with Spring AI document readers
- [ ] Async ingestion pipeline with **Apache Kafka** (document-uploaded events)
- [ ] Authentication and per-team document access control (Spring Security)
- [ ] Streaming responses (Server-Sent Events)
- [ ] Evaluation harness for retrieval quality (hit rate, groundedness)
- [ ] Deploy on **AWS** (ECS Fargate + RDS PostgreSQL with pgvector)
- [ ] Integration tests with Testcontainers

## Development workflow

Changes are developed on feature branches (for example `feature/spring-ai-rag-assistant`) and merged into `main` via pull requests.

## Author

**Rushikesh Jadhav** — Java Backend Developer (Spring Boot, Kafka, AWS), based in Pune, India, open to opportunities in Europe.
GitHub: [@Rushi-Jadhav-30](https://github.com/Rushi-Jadhav-30)
