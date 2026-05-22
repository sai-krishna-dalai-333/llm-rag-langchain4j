package com.llm_rag.example.controller;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class SimpleChatController {

    // Interface for the RAG-powered assistant
    interface RagAssistant {
        String chat(String message);
    }

    private final ChatLanguageModel chatModel;
    private final RagAssistant ragAssistant;

    public SimpleChatController(ChatLanguageModel chatModel, ContentRetriever contentRetriever) {
        this.chatModel = chatModel;

        // Initialize the RAG Assistant separately
        this.ragAssistant = AiServices.builder(RagAssistant.class)
                .chatLanguageModel(chatModel)
                .contentRetriever(contentRetriever)
                .build();
    }

    /**
     * URL 1: Standard Chat (No RAG)
     * Access via: http://localhost:8080/api/chat/simple
     */
    @GetMapping("/simple")
    public String simpleChat(@RequestParam(defaultValue = "Hello") String message) {
        try {
            return chatModel.chat(message);
        } catch (Exception e) {
            return "Error calling Gemini (Simple): " + e.getMessage();
        }
    }

    /**
     * URL 2: RAG-Augmented Chat (Uses your PDF)
     * Access via: http://localhost:8080/api/chat/rag
     */
    @GetMapping("/rag")
    public String ragChat(@RequestParam(defaultValue = "What is in the report?") String message) {
        try {
            return ragAssistant.chat(message);
        } catch (Exception e) {
            // If the RAG pipeline fails (e.g. PDF missing), it won't crash the Simple Chat
            return "RAG Pipeline Error: " + e.getMessage();
        }
    }
}