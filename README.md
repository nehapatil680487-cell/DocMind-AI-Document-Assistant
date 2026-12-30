# DocMind – AI-Powered Document Assistant Using RAG

## Project Overview

DocMind is an AI-powered document assistant that allows users to upload PDF documents and ask questions about their content using Natural Language Processing and Retrieval-Augmented Generation (RAG).

The application extracts text from uploaded PDFs, divides the content into smaller chunks, generates vector embeddings, and stores them in PostgreSQL. When a user asks a question, DocMind retrieves the most relevant document chunks using cosine similarity and generates a context-aware answer using a Large Language Model.

## Problem Statement

Reading and searching large PDF documents manually can be time-consuming. Finding specific information in research papers, reports, textbooks, and other documents can be difficult.

DocMind addresses this problem by allowing users to interact with their documents through a conversational AI interface.

## Key Features

- Upload PDF documents.
- Extract text from PDF files.
- Split extracted text into smaller chunks.
- Generate embeddings using Ollama.
- Store document information and embeddings in PostgreSQL.
- Retrieve relevant document chunks using cosine similarity.
- Generate answers using Retrieval-Augmented Generation.
- Ask questions about individual uploaded documents.
- View uploaded documents.
- Select and delete documents.
- Interactive React-based frontend.

## Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring AI
- REST APIs
- Apache PDFBox

### AI and RAG
- Ollama
- Llama 3.2
- Nomic Embed Text
- Embeddings
- Cosine Similarity
- Retrieval-Augmented Generation

### Database
- PostgreSQL
- JSONB

### Frontend
- React.js
- JavaScript
- HTML
- CSS
- Vite

### Development Tools
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Git
- GitHub

## System Workflow

1. User uploads a PDF document.
2. Backend extracts text using Apache PDFBox.
3. Extracted text is divided into smaller chunks.
4. Ollama generates embeddings for each chunk.
5. Document information and embeddings are stored in PostgreSQL.
6. User selects an uploaded document and asks a question.
7. The question is converted into an embedding.
8. Cosine similarity is calculated between the question embedding and stored document embeddings.
9. The most relevant chunks are retrieved.
10. Spring AI sends the retrieved context and question to Llama 3.2.
11. The AI generates an answer based on the retrieved document content.

## Project Structure

```text
DocMind_Project/
│
├── demo/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/docmind/demo/
│           │       ├── controller/
│           │       └── service/
│           └── resources/
│               └── application.properties
│
├── docmind-frontend/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   └── main.jsx
│   └── package.json
│
└── README.md
```

## Installation and Setup

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL
- Ollama
- IntelliJ IDEA

### 1. Download AI Models

```bash
ollama pull llama3.2
ollama pull nomic-embed-text
```

### 2. Configure PostgreSQL

Create a database named `docmind` and execute:

```sql
CREATE TABLE documents (
    id SERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE document_chunks (
    id SERIAL PRIMARY KEY,
    document_id INTEGER REFERENCES documents(id) ON DELETE CASCADE,
    chunk_text TEXT NOT NULL,
    embedding JSONB
);
```

### 3. Configure Backend

Update `application.properties` with your PostgreSQL credentials and Ollama configuration.

```properties
spring.application.name=DocMind
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3.2:latest
spring.ai.ollama.embedding.model=nomic-embed-text

spring.datasource.url=jdbc:postgresql://localhost:5432/docmind
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver
```

### 4. Start Backend

```bash
cd demo
.\mvnw.cmd spring-boot:run
```

Backend runs at:

`http://localhost:8080`

### 5. Start Frontend

Open another terminal:

```bash
cd docmind-frontend
npm install
npm run dev
```

Frontend runs at:

`http://localhost:5173`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/documents/upload` | Upload a PDF |
| GET | `/documents/all` | Retrieve uploaded documents |
| DELETE | `/documents/{id}` | Delete a document |
| GET | `/api/ask` | Ask questions about a document |
| GET | `/hello` | Test backend connection |

## Future Enhancements

- Source citations for generated answers.
- Chat history and conversation memory.
- Improved document retrieval.
- Support for scanned PDFs using OCR.
- Authentication and user management.
- Docker-based deployment.
- Cloud deployment.

## Project Objective

The objective of DocMind is to demonstrate how Large Language Models, embeddings, semantic search, and Retrieval-Augmented Generation can be integrated into a practical document question-answering application.

---

**DocMind – Making Documents Intelligent and Interactive.**