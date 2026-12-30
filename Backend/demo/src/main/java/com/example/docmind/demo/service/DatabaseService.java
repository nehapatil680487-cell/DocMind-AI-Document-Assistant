package com.example.docmind.demo.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class DatabaseService {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveDocument(
            String fileName,
            List<String> chunks,
            List<float[]> embeddings) {

        if (chunks.size() != embeddings.size()) {
            throw new IllegalArgumentException(
                    "Number of chunks and embeddings must match."
            );
        }

        String sql = """
                INSERT INTO documents (file_name)
                VALUES (?)
                RETURNING id
                """;

        Integer documentId = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                fileName
        );

        String chunkSql = """
                INSERT INTO document_chunks
                (document_id, chunk_text, embedding)
                VALUES (?, ?, CAST(? AS JSONB))
                """;

        for (int i = 0; i < chunks.size(); i++) {

            String embeddingJson =
                    Arrays.toString(embeddings.get(i));

            jdbcTemplate.update(
                    chunkSql,
                    documentId,
                    chunks.get(i),
                    embeddingJson
            );
        }
    }
}