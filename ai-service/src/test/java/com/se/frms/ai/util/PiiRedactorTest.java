package com.se.frms.ai.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PiiRedactorTest {

    private final PiiRedactor redactor = new PiiRedactor();

    @Test
    void redactsEmail() {
        assertThat(redactor.redact("contact me at jane.doe@example.com please"))
                .isEqualTo("contact me at [REDACTED_EMAIL] please");
    }

    @Test
    void redactsCardNumberWithSpaces() {
        assertThat(redactor.redact("card is 4111 1111 1111 1111"))
                .isEqualTo("card is [REDACTED_CARD]");
    }

    @Test
    void redactsCardNumberWithHyphens() {
        assertThat(redactor.redact("card: 4111-1111-1111-1111"))
                .isEqualTo("card: [REDACTED_CARD]");
    }

    @Test
    void redactsAadhaarNumber() {
        assertThat(redactor.redact("my aadhaar is 1234 5678 9012"))
                .isEqualTo("my aadhaar is [REDACTED_AADHAAR]");
    }

    @Test
    void redactsPan() {
        assertThat(redactor.redact("pan number ABCDE1234F"))
                .isEqualTo("pan number [REDACTED_PAN]");
    }

    @Test
    void redactsIfsc() {
        assertThat(redactor.redact("branch code HDFC0001234"))
                .isEqualTo("branch code [REDACTED_IFSC]");
    }

    @Test
    void redactsPhoneWithCountryCode() {
        assertThat(redactor.redact("call me at +91 98765 43210"))
                .isEqualTo("call me at [REDACTED_PHONE]");
    }

    @Test
    void redactsUsStylePhone() {
        assertThat(redactor.redact("reach us at (555) 123-4567"))
                .isEqualTo("reach us at [REDACTED_PHONE]");
    }

    @Test
    void redactsIpAddress() {
        assertThat(redactor.redact("request came from 192.168.1.1"))
                .isEqualTo("request came from [REDACTED_IP]");
    }

    @Test
    void redactsUnformattedLongDigitRun() {
        assertThat(redactor.redact("account 1234567890123"))
                .isEqualTo("account [REDACTED_NUMBER]");
    }

    @Test
    void leavesOrdinaryTextAlone() {
        String text = "What rules does this platform use to flag high-risk transactions?";
        assertThat(redactor.redact(text)).isEqualTo(text);
    }

    @Test
    void handlesNull() {
        assertThat(redactor.redact(null)).isNull();
    }
}
