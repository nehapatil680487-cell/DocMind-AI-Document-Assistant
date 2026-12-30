package com.example.docmind.demo;

import com.example.docmind.demo.service.RagService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DocumentChatController {

    private final RagService ragService;

    public DocumentChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/ask")
    public String askQuestion(
            @RequestParam String question,
            @RequestParam int documentId) {

        return ragService.askQuestion(question, documentId);
    }
}