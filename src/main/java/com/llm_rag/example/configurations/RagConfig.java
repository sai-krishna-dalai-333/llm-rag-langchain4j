package com.llm_rag.example.configurations;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever; // 💡 NEW PACKAGE
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever; // 💡 NEW CLASS
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class RagConfig {

    @Bean
    public EmbeddingModel embeddingModel(@Value("${gemini.api.key}") String apiKey) {
        return GoogleAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-embedding-001")
                .build();
    }

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    // 💡 FIXED: Using ContentRetriever instead of the deprecated Retriever
    @Bean
    public ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3)
                .minScore(0.6)
                .build();
    }

    @Bean
    public EmbeddingStoreIngestor ingestor(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) throws URISyntaxException {

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(500, 50))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        URL resourceUrl = getClass().getResource("/docs/dalai_sai_krishna.pdf");
        if (resourceUrl != null) {
            Path documentPath = Paths.get(resourceUrl.toURI());
            Document document = FileSystemDocumentLoader.loadDocument(documentPath, new ApachePdfBoxDocumentParser());
            ingestor.ingest(document);
            System.out.println("✅ Document ingested successfully!");
        } else {
            System.err.println("⚠️ Could not find /docs/dalai_sai_krishna.pdf in resources.");
        }

        return ingestor;
    }
}