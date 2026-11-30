package com.melvin.claims.claim.persistence;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "claims")
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference", nullable = false, unique = true, length = 40)
    private String reference;

    @Column(name = "claimant_id", nullable = false)
    private UUID claimantId;

    @Column(name = "assigned_staff_id")
    private UUID assignedStaffId;

    @Enumerated(EnumType.STRING)
    @Column(name = "claim_type", nullable = false, length = 16)
    private ClaimType claimType;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(name = "incident_description", nullable = false, columnDefinition = "text")
    private String incidentDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private ClaimStatus status;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreatedDate
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @LastModifiedDate
    private Instant updatedAt;

    protected Claim() {
    }

    public Claim(
            String reference,
            UUID claimantId,
            ClaimType claimType,
            LocalDate incidentDate,
            String incidentDescription
    ) {
        this.reference = reference;
        this.claimantId = claimantId;
        this.claimType = claimType;
        this.incidentDate = incidentDate;
        this.incidentDescription = incidentDescription;
        this.status = ClaimStatus.SUBMITTED;
    }

    public UUID getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public UUID getClaimantId() {
        return claimantId;
    }

    public UUID getAssignedStaffId() {
        return assignedStaffId;
    }

    public ClaimType getClaimType() {
        return claimType;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public String getIncidentDescription() {
        return incidentDescription;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void pickUp(UUID staffId) {
        assignedStaffId = java.util.Objects.requireNonNull(staffId);
        status = ClaimStatus.UNDER_REVIEW;
    }

    public void requestInformation() {
        status = ClaimStatus.AWAITING_INFORMATION;
    }

    public void provideInformation() {
        status = ClaimStatus.UNDER_REVIEW;
    }

    public void approve() {
        status = ClaimStatus.APPROVED;
    }

    public void reject() {
        status = ClaimStatus.REJECTED;
    }
}
