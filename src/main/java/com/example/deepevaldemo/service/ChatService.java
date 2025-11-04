package com.example.deepevaldemo.service;

import com.example.deepevaldemo.rag.ContextRetriever;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.bedrock.anthropic.BedrockAnthropicChatModel;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service responsible for handling chat interactions with AWS Bedrock.
 *
 * This service:
 * 1. Retrieves relevant context from the handbook
 * 2. Builds a prompt with system instructions and retrieved contexts
 * 3. Calls AWS Bedrock via Spring AI's ChatModel
 * 4. Returns the answer along with the contexts used
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final BedrockAnthropicChatModel chatModel;
    private final ContextRetriever contextRetriever;

    private static final String SYSTEM_INSTRUCTION = """
        You are a helpful assistant for TechCorp Solutions.
        Answer questions based on the provided context from the company handbook.
        Keep your answers grounded in the given context and be concise.
        If the context doesn't contain relevant information, say so clearly.
        """;

    /**
     * Process a user question by retrieving context and generating an answer.
     *
     * @param question The user's question
     * @return AskResponse containing the answer and contexts used
     */
    public AskResponse ask(String question) {
        log.debug("Processing question: {}", question);

        // Step 1: Retrieve relevant contexts (top 3 chunks)
        List<String> contexts = contextRetriever.retrieve(question, 3);
        log.debug("Retrieved {} contexts", contexts.size());

        // Step 2: Build the prompt with system instruction and contexts
        String contextText = contexts.isEmpty()
            ? "No relevant context found."
            : "Context:\n" + String.join("\n\n", contexts);

        String userPrompt = String.format("""
            %s

            Question: %s
            """, contextText, question);

        // Step 3: Call Bedrock via Spring AI
        var prompt = new Prompt(List.of(
            new SystemMessage(SYSTEM_INSTRUCTION),
            new UserMessage(userPrompt)
        ));

        log.debug("Calling Bedrock model");
        var response = chatModel.call(prompt);
        String answer = response.getResult().getOutput().getContent();

        log.debug("Received answer: {}", answer);

        return new AskResponse(answer, contexts);
    }

    /**
     * Response DTO for the ask operation.
     */
    public record AskResponse(String answer, List<String> contexts) {}
}
