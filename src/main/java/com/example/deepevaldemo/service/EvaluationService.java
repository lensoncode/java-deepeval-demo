package com.example.deepevaldemo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Service for capturing evaluation data for use with Deepeval (Python).
 *
 * This service appends evaluation records as newline-delimited JSON (NDJSON)
 * to a dataset file that can later be consumed by Deepeval for metrics like:
 * - Answer relevancy
 * - Faithfulness (hallucination detection)
 * - Contextual precision/recall
 *
 * The NDJSON format allows for easy streaming and incremental processing.
 */
@Slf4j
@Service
public class EvaluationService {

    @Value("${evaluation.output-dir}")
    private String outputDir;

    @Value("${evaluation.dataset-file}")
    private String datasetFile;

    private final ObjectMapper objectMapper;
    private Path datasetPath;

    public EvaluationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Initialize the evaluation directory and file at startup.
     */
    @PostConstruct
    public void init() throws IOException {
        Path dir = Path.of(outputDir);
        if (!Files.exists(dir)) {
            log.info("Creating evaluation directory: {}", dir);
            Files.createDirectories(dir);
        }

        datasetPath = dir.resolve(datasetFile);
        if (!Files.exists(datasetPath)) {
            log.info("Creating evaluation dataset file: {}", datasetPath);
            Files.createFile(datasetPath);
        }

        log.info("Evaluation service initialized. Dataset: {}", datasetPath);
    }

    /**
     * Append an evaluation record to the dataset file.
     *
     * @param request The evaluation capture request
     * @return CaptureResponse with status and total count
     */
    public CaptureResponse captureEvaluation(CaptureRequest request) throws IOException {
        // Build the evaluation record
        Map<String, Object> record = Map.of(
            "question", request.question(),
            "answer", request.answer(),
            "contexts", request.contexts(),
            "expected", request.expected(),
            "timestamp", Instant.now().toString()
        );

        // Serialize as single-line JSON
        String jsonLine = objectMapper.writeValueAsString(record) + "\n";

        // Append to file
        Files.writeString(datasetPath, jsonLine,
            StandardOpenOption.APPEND, StandardOpenOption.CREATE);

        // Count total records
        long totalRecords = Files.lines(datasetPath).count();

        log.info("Captured evaluation record. Total records: {}", totalRecords);

        return new CaptureResponse(true, totalRecords);
    }

    /**
     * Request DTO for capturing evaluation data.
     */
    public record CaptureRequest(
        String question,
        String answer,
        List<String> contexts,
        String expected
    ) {}

    /**
     * Response DTO for capture operation.
     */
    public record CaptureResponse(boolean ok, long count) {}
}
