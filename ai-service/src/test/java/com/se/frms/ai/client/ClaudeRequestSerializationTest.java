package com.se.frms.ai.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.se.frms.ai.client.ClaudeClient.ClaudeMessage;
import com.se.frms.ai.client.ClaudeClient.ClaudeRequest;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Proves the system prompt actually ends up in the serialized request body, via Anthropic's
 * dedicated top-level "system" field rather than embedded in a message - the thing a curl
 * test against a missing API key can't prove, because ClaudeClient.send() rejects before the
 * request body is even built. No API key/network call needed - this is pure serialization.
 */
class ClaudeRequestSerializationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void includesSystemFieldWhenProvided() throws Exception {
        ClaudeRequest request = new ClaudeRequest(
                "claude-sonnet-5-5", 1024, "You are the FRMS platform assistant.",
                List.of(new ClaudeMessage("user", "hello")));

        String json = objectMapper.writeValueAsString(request);

        assertThat(json).contains("\"system\":\"You are the FRMS platform assistant.\"");
    }

    @Test
    void omitsSystemFieldWhenNull() throws Exception {
        ClaudeRequest request = new ClaudeRequest(
                "claude-sonnet-5-5", 1024, null,
                List.of(new ClaudeMessage("user", "hello")));

        String json = objectMapper.writeValueAsString(request);

        assertThat(json).doesNotContain("system");
    }
}
