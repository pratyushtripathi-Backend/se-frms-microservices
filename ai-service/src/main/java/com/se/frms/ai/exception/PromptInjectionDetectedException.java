package com.se.frms.ai.exception;

/** Thrown by PromptInjectionGuard when a chat message/history turn matches a known
 * prompt-injection phrasing - rejected before it ever reaches Claude. */
public class PromptInjectionDetectedException extends RuntimeException {

    public PromptInjectionDetectedException(String message) {
        super(message);
    }
}
