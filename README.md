# Spring AI RAG Chatbot

A Retrieval-Augmented Generation (RAG) chatbot built with Spring AI, Vaadin, and PostgreSQL with PGVector extension. Upload documents and ask questions to receive AI-powered answers based on your document content.

## Features

- **Document Upload**: Support for text, Markdown, and PDF files
- **Semantic Search**: Uses PGVector with HNSW indexing for fast similarity search
- **Conversation History**: Maintains context across multiple questions
- **Modern UI**: Built with Vaadin for a responsive web interface
- **Docker Integration**: Automatic PostgreSQL setup with Docker Compose

## Technology Stack

- **Backend**: Spring Boot 3.2.4, Spring AI 1.0.0-M1
- **Frontend**: Vaadin 24.3.10
- **Database**: PostgreSQL 16 with pgvector extension
- **AI Model**: OpenAI GPT-4o-mini
- **Document Processing**: Apache Tika
- **Embeddings**: OpenAI embeddings (1536 dimensions)

## Prerequisites

- Java 21 JDK (with `javac`)
- Docker Desktop with WSL2 integration (if on Windows/WSL)
- OpenAI API Key

## Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd genai_project
```

### 2. Set OpenAI API Key

```bash
export OPENAI_API_KEY=your-openai-api-key-here
```

### 3. Run the Application

The Maven Wrapper is included, so you don't need to install Maven:

```bash
./mvnw spring-boot:run
```

The application will:
- Automatically start a PostgreSQL container via Docker Compose
- Initialize the pgvector extension
- Start the web server on `http://localhost:8080`

## Usage

1. Open your browser and navigate to `http://localhost:8080`
2. Upload one or more documents (`.txt`, `.md`, or `.pdf`)
3. Type your question in the chat input
4. The AI will search through your uploaded documents and provide context-aware answers

## Project Structure

```
genai_project/
├── src/
│   ├── main/
│   │   ├── java/com/example/rag/
│   │   │   ├── RagSpringAiApplication.java  # Main application class
│   │   │   ├── ChatService.java             # RAG logic with advisors
│   │   │   └── MainView.java                # Vaadin UI
│   │   └── resources/
│   │       └── application.properties       # Configuration
│   └── test/
├── frontend/                                # Vaadin frontend files
├── compose.yaml                             # Docker Compose configuration
└── pom.xml                                  # Maven dependencies
```

## Configuration

The application is configured to use the following default settings:

- **Model**: GPT-4o-mini
- **Vector Store**: PGVector with HNSW index
- **Distance Metric**: Cosine similarity
- **Embedding Dimensions**: 1536

These can be modified in `src/main/resources/application.properties`.

## How It Works

1. **Document Upload**: When you upload a file, it is:
   - Parsed using Apache Tika
   - Split into chunks using a token-based text splitter
   - Converted to embeddings using OpenAI's embedding model
   - Stored in PostgreSQL with the pgvector extension

2. **Question Answering**: When you ask a question:
   - The question is converted to an embedding
   - Similar document chunks are retrieved using vector similarity search
   - The relevant chunks are sent to GPT-4o-mini as context
   - The AI generates an answer based on the retrieved information