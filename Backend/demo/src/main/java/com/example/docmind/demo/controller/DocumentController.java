package com.example.docmind.demo.controller;

import com.example.docmind.demo.service.PdfService;
import com.example.docmind.demo.service.ChunkService;
import com.example.docmind.demo.service.EmbeddingService;
import com.example.docmind.demo.service.DatabaseService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final PdfService pdfService;
    private final ChunkService chunkService;
    private final EmbeddingService embeddingService;
    private final DatabaseService databaseService;

    public DocumentController(
            PdfService pdfService,
            ChunkService chunkService,
            EmbeddingService embeddingService,
            DatabaseService databaseService) {

        this.pdfService = pdfService;
        this.chunkService = chunkService;
        this.embeddingService = embeddingService;
        this.databaseService = databaseService;
    }

    @PostMapping("/upload")
    public String uploadDocument(@RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            return "Please select a PDF file.";
        }

        String extractedText = pdfService.extractText(file);

        if (extractedText.isBlank()) {
            return "No readable text found in this PDF.";
        }

        List<String> chunks = chunkService.splitIntoChunks(extractedText);

        List<float[]> embeddings = new ArrayList<>();

        for (String chunk : chunks) {
            embeddings.add(embeddingService.generateEmbedding(chunk));
        }

        databaseService.saveDocument(
                file.getOriginalFilename(),
                chunks,
                embeddings
        );

        return "PDF uploaded successfully!\n"
                + "Total chunks: " + chunks.size() + "\n"
                + "Embeddings generated and saved in PostgreSQL!";
    }
}