package com.example.docmind.demo.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class SearchService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingService embeddingService;

    public SearchService(JdbcTemplate jdbcTemplate,
                         EmbeddingService embeddingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingService = embeddingService;
    }

    public List<Map<String, Object>> searchSimilarChunks(
            String question, int documentId) {

        float[] questionEmbedding =
                embeddingService.generateEmbedding(question);

        String sql = """
                SELECT dc.chunk_text, dc.embedding, d.file_name
                FROM document_chunks dc
                JOIN documents d ON dc.document_id = d.id
                WHERE dc.embedding IS NOT NULL
                AND dc.document_id = ?
                """;

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(sql, documentId);

        List<SearchResult> results = new ArrayList<>();

        for (Map<String, Object> row : rows) {

            String chunkText = (String) row.get("chunk_text");
            String fileName = (String) row.get("file_name");
            String embeddingJson = row.get("embedding").toString();

            float[] storedEmbedding = parseEmbedding(embeddingJson);

            double similarity = calculateCosineSimilarity(
                    questionEmbedding, storedEmbedding);

            results.add(new SearchResult(
                    chunkText, fileName, similarity));
        }

        results.sort(
                Comparator.comparingDouble(SearchResult::getSimilarity)
                        .reversed());

        List<Map<String, Object>> relevantChunks = new ArrayList<>();

        for (int i = 0; i < Math.min(3, results.size()); i++) {

            SearchResult result = results.get(i);

            relevantChunks.add(Map.of(
                    "text", result.getText(),
                    "fileName", result.getFileName(),
                    "similarity", result.getSimilarity()
            ));
        }

        return relevantChunks;
    }

    private float[] parseEmbedding(String json) {

        String cleaned = json.replace("[", "")
                .replace("]", "").trim();

        if (cleaned.isEmpty()) {
            return new float[0];
        }

        String[] values = cleaned.split(",");
        float[] embedding = new float[values.length];

        for (int i = 0; i < values.length; i++) {
            embedding[i] = Float.parseFloat(values[i].trim());
        }

        return embedding;
    }

    private double calculateCosineSimilarity(
            float[] vectorA, float[] vectorB) {

        if (vectorA.length != vectorB.length ||
                vectorA.length == 0) {
            return 0;
        }

        double dotProduct = 0;
        double magnitudeA = 0;
        double magnitudeB = 0;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            magnitudeA += vectorA[i] * vectorA[i];
            magnitudeB += vectorB[i] * vectorB[i];
        }

        if (magnitudeA == 0 || magnitudeB == 0) {
            return 0;
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }

    private static class SearchResult {

        private final String text;
        private final String fileName;
        private final double similarity;

        public SearchResult(String text, String fileName,
                            double similarity) {
            this.text = text;
            this.fileName = fileName;
            this.similarity = similarity;
        }

        public String getText() {
            return text;
        }

        public String getFileName() {
            return fileName;
        }

        public double getSimilarity() {
            return similarity;
        }
    }
}