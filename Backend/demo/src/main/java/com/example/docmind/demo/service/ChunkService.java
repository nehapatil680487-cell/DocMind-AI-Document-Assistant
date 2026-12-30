package com.example.docmind.demo.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkService {

    public List<String> splitIntoChunks(String text) {

        List<String> chunks = new ArrayList<>();

        int chunkSize = 700;
        int overlap = 100;

        int start = 0;

        while (start < text.length()) {

            int end = Math.min(start + chunkSize, text.length());

            String chunk = text.substring(start, end);

            chunks.add(chunk);

            start = end - overlap;

            if (start < 0) {
                start = 0;
            }

            if (end == text.length()) {
                break;
            }
        }

        return chunks;
    }
}