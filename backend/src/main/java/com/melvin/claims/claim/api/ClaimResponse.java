package com.melvin.claims.claim.api;

import com.melvin.claims.claim.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ClaimResponse(
        UUID id, String reference, ClaimType claimType, LocalDate incidentDate,
        String incidentDescription, ClaimStatus status, UUID assignedStaffId,
        Instant createdAt, Instant updatedAt, List<HistoryEntry> history
) {
    public record HistoryEntry(Long id, ClaimAction action, ClaimStatus previousStatus,
                               ClaimStatus nextStatus, String details, Long requestEventId,
                               Instant occurredAt) {}
}
