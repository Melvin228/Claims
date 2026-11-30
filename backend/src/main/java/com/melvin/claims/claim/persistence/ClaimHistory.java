package com.melvin.claims.claim.persistence;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "claim_history")
@EntityListeners(AuditingEntityListener.class)
public class ClaimHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "claim_id", nullable = false, updatable = false)
    private UUID claimId;

    @Column(name = "actor_identity_id", nullable = false, updatable = false)
    private UUID actorIdentityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24, updatable = false)
    private ClaimAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 24, updatable = false)
    private ClaimStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "next_status", nullable = false, length = 24, updatable = false)
    private ClaimStatus nextStatus;

    @Column(columnDefinition = "text", updatable = false)
    private String details;

    @Column(name = "request_event_id", updatable = false)
    private Long requestEventId;

    @CreatedDate
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected ClaimHistory() {
    }

    public ClaimHistory(
            UUID claimId,
            UUID actorIdentityId,
            ClaimAction action,
            ClaimStatus previousStatus,
            ClaimStatus nextStatus,
            String details,
            Long requestEventId
    ) {
        this.claimId = claimId;
        this.actorIdentityId = actorIdentityId;
        this.action = action;
        this.previousStatus = previousStatus;
        this.nextStatus = nextStatus;
        this.details = details;
        this.requestEventId = requestEventId;
    }

    public Long getId() {
        return id;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public UUID getActorIdentityId() {
        return actorIdentityId;
    }

    public ClaimAction getAction() {
        return action;
    }

    public ClaimStatus getPreviousStatus() {
        return previousStatus;
    }

    public ClaimStatus getNextStatus() {
        return nextStatus;
    }

    public String getDetails() {
        return details;
    }

    public Long getRequestEventId() {
        return requestEventId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}