# Spring Boot RAG (Retrieval-Augmented Generation) Application

A modern Retrieval-Augmented Generation system built with Spring Boot 3.2, Spring AI, and vector databases for intelligent document retrieval and LLM-powered responses.

## Features

- **Document Management**: Upload, parse, and store documents
- **Vector Embeddings**: Generate and store document embeddings using OpenAI
- **Similarity Search**: Find relevant documents using vector similarity
- **LLM Integration**: Query documents with GPT powered by context from vector search
- **REST API**: Complete REST API for document management and querying

## Tech Stack

- **Framework**: Spring Boot 3.2.2
- **Java Version**: 17+
- **Build Tool**: Maven
- **Vector Database**: PostgreSQL with pgvector
- **LLM Provider**: OpenAI
- **Spring AI Version**: 0.8.1

## Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+ (with pgvector extension)
- OpenAI API Key

## Getting Started

### 1. Clone and Setup

```bash
cd spring-rag
```

### 2. Configure Environment

Create `src/main/resources/application-local.properties`:

```properties
# OpenAI Configuration
spring.ai.openai.api-key=your-openai-api-key

# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/rag_db
spring.datasource.username=postgres
spring.datasource.password=your-password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### 3. Setup PostgreSQL

```sql
-- Create database
CREATE DATABASE rag_db;

-- Connect to database
\c rag_db

-- Install pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;
```

### 4. Build and Run

```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Document Management
- `POST /api/documents/upload` - Upload a document
- `GET /api/documents` - List all documents
- `GET /api/documents/{id}` - Get document details
- `DELETE /api/documents/{id}` - Delete a document

### Query RAG
- `POST /api/rag/query` - Submit a query with RAG processing

## Project Structure

```
src/
├── main/
│   ├── java/com/example/rag/
│   │   ├── controller/       # REST controllers
│   │   ├── service/          # Business logic
│   │   ├── model/            # JPA entities
│   │   ├── repository/       # Data access
│   │   └── RagApplication.java
│   └── resources/
│       └── application.properties
└── test/
```

## Development

### Running Tests

```bash
mvn test
```

### Building Docker Image

```bash
mvn spring-boot:build-image
```

## Configuration

Key configuration properties in `application.properties`:

| Property | Purpose |
|----------|---------|
| `spring.ai.openai.api-key` | OpenAI API authentication |
| `spring.ai.embedding.model.name` | Embedding model (default: text-embedding-3-small) |
| `spring.jpa.hibernate.ddl-auto` | Database schema generation |

## Architecture

The application follows a layered architecture:

1. **Controller Layer** - HTTP endpoints
2. **Service Layer** - Business logic and RAG orchestration
3. **Repository Layer** - Data persistence
4. **Model Layer** - JPA entities and DTOs

## RAG Pipeline

1. **Document Ingestion**: Upload documents
2. **Chunking**: Split documents into manageable chunks
3. **Embedding**: Generate vector embeddings for chunks
4. **Storage**: Store embeddings in pgvector
5. **Query Processing**: Accept user query
6. **Retrieval**: Find similar documents using vector search
7. **Generation**: Use LLM to generate response with retrieved context

## Contributing

Please follow Spring Boot coding conventions and include tests for new features.

## License

This project is open source and available under the MIT License.

## Support

For issues and questions, please refer to the Spring AI documentation:
- [Spring AI Documentation](https://spring.io/projects/spring-ai)
- [OpenAI API Documentation](https://platform.openai.com/docs)
