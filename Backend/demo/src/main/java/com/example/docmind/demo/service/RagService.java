package com.example.docmind.demo.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final SearchService searchService;

    public RagService(ChatClient.Builder builder,
                      SearchService searchService) {
        this.chatClient = builder.build();
        this.searchService = searchService;
    }

    public String askQuestion(String question, int documentId) {

        List<Map<String, Object>> relevantChunks =
                searchService.searchSimilarChunks(question, documentId);

        if (relevantChunks.isEmpty()) {
            return "No relevant information found in this document.";
        }

        StringBuilder context = new StringBuilder();

        for (Map<String, Object> chunk : relevantChunks) {
            context.append("Source: ")
                    .append(chunk.get("fileName"))
                    .append("\nSimilarity: ")
                    .append(chunk.get("similarity"))
                    .append("\nContent: ")
                    .append(chunk.get("text"))
                    .append("\n\n");
        }

        String prompt = """
                You are DocMind, an AI document assistant.

                Answer the user's question using ONLY the context below.
                Do not invent information.

                If the answer is unavailable, say:
                "The uploaded document does not contain this information."

                Context:
                %s

                User Question:
                %s
                """.formatted(context, question);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}