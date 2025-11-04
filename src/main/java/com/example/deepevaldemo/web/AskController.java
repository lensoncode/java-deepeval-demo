package com.example.deepevaldemo.web;

import com.example.deepevaldemo.service.ChatService;
import com.example.deepevaldemo.service.EvaluationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * REST controller providing endpoints for chat and evaluation capture.
 *
 * Endpoints:
 * - POST /ask: Submit a question and get an AI-generated answer with contexts
 * - POST /eval-capture: Capture evaluation data for later analysis with Deepeval
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class AskController {

    private final ChatService chatService;
    private final EvaluationService evaluationService;

    /**
     * Ask endpoint: submit a question and receive an answer with context.
     *
     * Example request:
     * POST /ask
     * {"question": "Who is the CEO?"}
     *
     * Example response:
     * {"answer": "Alice Smith is the CEO...", "contexts": ["Company Overview..."]}
     */
    @PostMapping("/ask")
    public ResponseEntity<ChatService.AskResponse> ask(@Valid @RequestBody AskRequest request) {
        log.info("Received ask request: {}", request.question());

        ChatService.AskResponse response = chatService.ask(request.question());

        return ResponseEntity.ok(response);
    }

    /**
     * Evaluation capture endpoint: store evaluation data for Deepeval analysis.
     *
     * Example request:
     * POST /eval-capture
     * {
     *   "question": "Who is the CEO?",
     *   "answer": "Alice Smith",
     *   "contexts": ["Company Overview..."],
     *   "expected": "Alice Smith is the CEO"
     * }
     *
     * Example response:
     * {"ok": true, "count": 5}
     */
    @PostMapping("/eval-capture")
    public ResponseEntity<EvaluationService.CaptureResponse> captureEvaluation(
            @Valid @RequestBody EvalCaptureRequest request) {
        log.info("Received eval-capture request for question: {}", request.question());

        try {
            var captureRequest = new EvaluationService.CaptureRequest(
                request.question(),
                request.answer(),
                request.contexts(),
                request.expected()
            );

            EvaluationService.CaptureResponse response =
                evaluationService.captureEvaluation(captureRequest);

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            log.error("Failed to capture evaluation data", e);
            return ResponseEntity.internalServerError()
                .body(new EvaluationService.CaptureResponse(false, 0));
        }
    }

    /**
     * Request DTO for /ask endpoint
     */
    public record AskRequest(@NotBlank(message = "Question is required") String question) {}

    /**
     * Request DTO for /eval-capture endpoint
     */
    public record EvalCaptureRequest(
        @NotBlank(message = "Question is required") String question,
        @NotBlank(message = "Answer is required") String answer,
        @NotEmpty(message = "Contexts are required") List<String> contexts,
        @NotBlank(message = "Expected answer is required") String expected
    ) {}
}
