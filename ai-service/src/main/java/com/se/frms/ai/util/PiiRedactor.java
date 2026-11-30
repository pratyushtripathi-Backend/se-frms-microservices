package com.se.frms.ai.util;

import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Strips the obvious PII shapes out of any text before it leaves this service for the Claude
 * API, and before it's persisted to the audit log - the proposal's stated mitigation
 * ("redaction step built into ai-service itself... before any external API call"). Chat is
 * free text a human can type or paste anything into, so this has to catch more than just
 * unbroken digit runs - card/Aadhaar numbers, phone numbers etc. are usually typed with
 * spaces or hyphens, which a plain \d{9,} pattern never matches. Structured patterns run
 * first so a grouped number (e.g. a card number) is tagged by what it is, before the
 * generic digit-run catch-all would otherwise only match one group of it. Not a full
 * PII-detection system - still regex-based, still has false negatives (e.g. names,
 * addresses) - but covers every shape of identifier this platform actually handles.
 */
@Component
public class PiiRedactor {

    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    // Indian bank branch code, e.g. HDFC0001234.
    private static final Pattern IFSC = Pattern.compile("\\b[A-Z]{4}0[A-Z0-9]{6}\\b");

    // Indian tax ID, e.g. ABCDE1234F.
    private static final Pattern PAN = Pattern.compile("\\b[A-Z]{5}\\d{4}[A-Z]\\b");

    // Card number grouped in 4s, 13-19 digits total (covers most real card lengths).
    private static final Pattern CARD_GROUPED = Pattern.compile(
            "\\b\\d{4}[ -]\\d{4}[ -]\\d{4}[ -]\\d{1,7}\\b");

    // Aadhaar number, exactly 3 groups of 4 digits.
    private static final Pattern AADHAAR = Pattern.compile("\\b\\d{4}[ -]\\d{4}[ -]\\d{4}\\b");

    // Phone numbers with a country code, or US-style parens - the formats the card/Aadhaar
    // patterns above won't already have claimed.
    private static final Pattern PHONE = Pattern.compile(
            "(?:\\+\\d{1,3}[ -]?\\d{4,5}[ -]?\\d{4,6})|(?:\\(\\d{3}\\)[ -]?\\d{3}[ -]?\\d{4})");

    private static final Pattern IPV4 = Pattern.compile(
            "\\b(?:(?:25[0-5]|2[0-4]\\d|1?\\d{1,2})\\.){3}(?:25[0-5]|2[0-4]\\d|1?\\d{1,2})\\b");

    // Catch-all for anything structured above didn't match - unformatted card/account/SSN
    // numbers typed as one continuous run.
    private static final Pattern LONG_DIGIT_RUN = Pattern.compile("\\b\\d{9,}\\b");

    public String redact(String text) {
        if (text == null) {
            return null;
        }
        String redacted = text;
        redacted = EMAIL.matcher(redacted).replaceAll("[REDACTED_EMAIL]");
        redacted = IFSC.matcher(redacted).replaceAll("[REDACTED_IFSC]");
        redacted = PAN.matcher(redacted).replaceAll("[REDACTED_PAN]");
        redacted = CARD_GROUPED.matcher(redacted).replaceAll("[REDACTED_CARD]");
        redacted = AADHAAR.matcher(redacted).replaceAll("[REDACTED_AADHAAR]");
        redacted = PHONE.matcher(redacted).replaceAll("[REDACTED_PHONE]");
        redacted = IPV4.matcher(redacted).replaceAll("[REDACTED_IP]");
        redacted = LONG_DIGIT_RUN.matcher(redacted).replaceAll("[REDACTED_NUMBER]");
        return redacted;
    }
}
