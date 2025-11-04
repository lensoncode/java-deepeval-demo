package com.example.deepevaldemo.rag;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple in-memory context retriever for RAG (Retrieval-Augmented Generation).
 *
 * This component loads a handbook text file at startup, splits it into chunks,
 * and provides naive retrieval based on token overlap scoring (simplified TF-IDF).
 *
 * For a production system, you would use:
 * - Vector database (Pinecone, Weaviate, Milvus)
 * - Proper embeddings (OpenAI, Cohere, local models)
 * - Semantic similarity (cosine similarity on embeddings)
 *
 * This implementation keeps things simple for demo purposes.
 */
@Slf4j
@Component
public class ContextRetriever {

    private List<String> chunks;
    private List<Set<String>> chunkTokens;

    /**
     * Load and parse the handbook.txt file at application startup.
     * Splits content into paragraph-based chunks for retrieval.
     */
    @PostConstruct
    public void init() throws IOException {
        log.info("Loading handbook content for context retrieval");

        var resource = new ClassPathResource("handbook.txt");
        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String content = reader.lines().collect(Collectors.joining("\n"));

            // Split by double newline to get paragraphs as chunks
            chunks = Arrays.stream(content.split("\n\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

            // Pre-process: tokenize each chunk for scoring
            chunkTokens = chunks.stream()
                .map(this::tokenize)
                .toList();

            log.info("Loaded {} chunks from handbook", chunks.size());
        }
    }

    /**
     * Retrieve the top-k most relevant chunks for a given query.
     * Uses simple token overlap scoring (count of matching tokens).
     *
     * @param query The user's question
     * @param k Number of chunks to return
     * @return List of relevant text chunks
     */
    public List<String> retrieve(String query, int k) {
        if (chunks == null || chunks.isEmpty()) {
            log.warn("No chunks available for retrieval");
            return List.of();
        }

        Set<String> queryTokens = tokenize(query);

        // Score each chunk by counting overlapping tokens
        record ScoredChunk(String text, double score) {}

        List<ScoredChunk> scored = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            double score = calculateOverlap(queryTokens, chunkTokens.get(i));
            scored.add(new ScoredChunk(chunks.get(i), score));
        }

        // Sort by score descending and take top k
        return scored.stream()
            .sorted((a, b) -> Double.compare(b.score(), a.score()))
            .limit(k)
            .map(ScoredChunk::text)
            .toList();
    }

    /**
     * Simple tokenization: lowercase, split on non-alphanumeric, filter stopwords.
     */
    private Set<String> tokenize(String text) {
        Set<String> stopwords = Set.of("the", "a", "an", "and", "or", "but", "in", "on", "at",
            "to", "for", "of", "is", "are", "was", "were", "be", "been", "being", "have", "has",
            "had", "do", "does", "did", "will", "would", "could", "should", "may", "might", "can");

        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
            .filter(token -> token.length() > 2)
            .filter(token -> !stopwords.contains(token))
            .collect(Collectors.toSet());
    }

    /**
     * Calculate overlap score between query tokens and chunk tokens.
     * Returns the ratio of matching tokens.
     */
    private double calculateOverlap(Set<String> queryTokens, Set<String> chunkTokens) {
        if (queryTokens.isEmpty()) {
            return 0.0;
        }

        long matches = queryTokens.stream()
            .filter(chunkTokens::contains)
            .count();

        return (double) matches / queryTokens.size();
    }
}
