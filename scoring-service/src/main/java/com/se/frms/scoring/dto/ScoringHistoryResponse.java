package com.se.frms.scoring.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScoringHistoryResponse(
        UUID id,
        UUID transactionId,
        Integer totalRiskScore,
        Boolean status,
        String createdBy,
        LocalDateTime createdDate,
        LocalDateTime updatedAt,
        // Evaluation-only AI shadow score - null until the async call completes; see
        // AiScoringAsyncService. Never used for ALLOW/REVIEW/BLOCK.
        Double aiRiskScore,
        Integer combinedRiskScore,
        String aiReasoning
) {
}
