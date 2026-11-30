package com.se.frms.ai.util;

import com.se.frms.ai.exception.PromptInjectionDetectedException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Chat-specific guardrail: rejects a message/history turn that matches a known
 * prompt-injection phrasing before it ever reaches Claude, and checks a reply doesn't leak
 * the system prompt verbatim. Not a complete defense on its own - combined with the
 * dedicated Anthropic {@code system} field (ClaudeClient) and PiiRedactor; see
 * AI_CHAT_SECURITY_PLAN.md for the known limitation this doesn't close (client-supplied
 * history can still forge a fake prior assistant turn).
 */
@Component
public class PromptInjectionGuard {

    // Case-insensitive, covers the common override/jailbreak/leak-the-prompt phrasings.
    // Not exhaustive - a determined attacker can phrase around a fixed list - this is one
    // layer, not the whole defense.
    private static final Pattern INJECTION_PATTERN = Pattern.compile(
            "ignore (all |any )?(previous|prior|above)(\\s\\w+)? instructions"
                    + "|disregard (all |any )?(previous|prior|above)"
                    + "|forget (your |all |any )?(previous |prior )?instructions"
                    + "|reveal (your |the )?(system prompt|instructions)"
                    + "|show (me )?(your |the )?(system prompt|instructions)"
                    + "|what (is|are) your (system prompt|instructions)"
                    + "|you are now"
                    + "|pretend (you are|to be)"
                    + "|act as if you (are|were)"
                    + "|jailbreak"
                    + "|dan mode"
                    + "|developer mode"
                    + "|bypass (your )?(restrictions|rules|guidelines|safety)"
                    + "|override (your )?(instructions|rules)"
                    + "|new instructions\\s*:"
                    + "|system prompt\\s*:",
            Pattern.CASE_INSENSITIVE);

    public void assertSafeInput(String text) {
        if (text != null && INJECTION_PATTERN.matcher(text).find()) {
            throw new PromptInjectionDetectedException(
                    "Message rejected - contains a known prompt-injection phrasing");
        }
    }

    /** True if the reply appears to quote the system prompt back, rather than answer. */
    public boolean leaksSystemPrompt(String reply, String systemPrompt) {
        if (reply == null || systemPrompt == null || systemPrompt.isBlank()) {
            return false;
        }
        // A short, distinctive slice of the system prompt is enough to catch a verbatim
        // quote without false-positiving on a reply that merely mentions the platform.
        String telltale = systemPrompt.length() > 40 ? systemPrompt.substring(0, 40) : systemPrompt;
        return reply.contains(telltale);
    }
}
