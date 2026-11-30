package com.melvin.claims.claim.service;

import com.melvin.claims.claim.api.ClaimRequests;
import com.melvin.claims.claim.api.ClaimResponse;
import com.melvin.claims.claim.persistence.*;
import com.melvin.claims.claim.repository.ClaimHistoryRepository;
import com.melvin.claims.claim.repository.ClaimRepository;
import com.melvin.claims.identity.persistence.UserIdentity;
import com.melvin.claims.identity.persistence.UserRole;
import com.melvin.claims.identity.repository.UserIdentityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ClaimWorkflowService {
    private final ClaimRepository claims;
    private final ClaimHistoryRepository history;
    private final UserIdentityRepository identities;

    public ClaimWorkflowService(ClaimRepository claims, ClaimHistoryRepository history,
                                UserIdentityRepository identities) {
        this.claims = claims;
        this.history = history;
        this.identities = identities;
    }

    @Transactional
    public ClaimResponse submit(Principal principal, ClaimRequests.Submit body) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMANT);
        final String reference = body.claimType().getCode() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Claim claim = claims.save(new Claim(reference, user.getId(),
                body.claimType(), body.incidentDate(), body.incidentDescription().strip()));
        return appendHistoryAndRespond(claim, user, ClaimAction.SUBMITTED, null, null, null);
    }

    public List<ClaimResponse> myClaims(Principal principal) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMANT);
        return claims.findByClaimantIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(claim -> response(claim, List.of())).toList();
    }

    public List<ClaimResponse> staffQueue(Principal principal) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMS_STAFF);
        return claims.findByAssignedStaffIdIsNullOrAssignedStaffIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(claim -> response(claim, List.of())).toList();
    }

    public ClaimResponse detail(Principal principal, UUID id) {
        UserIdentity user = actor(principal);
        Claim claim = load(id);
        boolean visible = user.getRole() == UserRole.CLAIMANT
                ? user.getId().equals(claim.getClaimantId())
                : claim.getAssignedStaffId() == null || user.getId().equals(claim.getAssignedStaffId());
        if (!visible) throw missingClaim();
        return withHistory(claim);
    }

    @Transactional
    public ClaimResponse pickup(Principal principal, UUID id) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMS_STAFF);
        Claim claim = load(id);
        requireStatus(claim, ClaimStatus.SUBMITTED);
        claim.pickUp(user.getId());
        return appendHistoryAndRespond(claim, user, ClaimAction.PICKED_UP, ClaimStatus.SUBMITTED, null, null);
    }

    @Transactional
    public ClaimResponse requestInformation(Principal principal, UUID id, String question) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMS_STAFF);
        Claim claim = assignedClaim(id, user);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);
        claim.requestInformation();
        return appendHistoryAndRespond(claim, user, ClaimAction.INFORMATION_REQUESTED,
                ClaimStatus.UNDER_REVIEW, question.strip(), null);
    }

    @Transactional
    public ClaimResponse reply(Principal principal, UUID id, Long requestId, String answer) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMANT);
        Claim claim = load(id);
        if (!user.getId().equals(claim.getClaimantId())) throw missingClaim();
        requireStatus(claim, ClaimStatus.AWAITING_INFORMATION);
        boolean open = history.findFirstByClaimIdOrderByIdDesc(id)
                .filter(event -> event.getAction() == ClaimAction.INFORMATION_REQUESTED)
                .filter(event -> Objects.equals(event.getId(), requestId)).isPresent();
        if (!open) throw new ResponseStatusException(HttpStatus.CONFLICT, "That information request is no longer open.");
        claim.provideInformation();
        return appendHistoryAndRespond(claim, user, ClaimAction.INFORMATION_PROVIDED,
                ClaimStatus.AWAITING_INFORMATION, answer.strip(), requestId);
    }

    @Transactional
    public ClaimResponse decide(Principal principal, UUID id, ClaimRequests.Decision body) {
        UserIdentity user = requireRole(principal, UserRole.CLAIMS_STAFF);
        Claim claim = assignedClaim(id, user);
        requireStatus(claim, ClaimStatus.UNDER_REVIEW);
        String reason = body.reason() == null ? null : body.reason().strip();
        if (body.outcome() == ClaimRequests.Outcome.REJECTED) {
            if (reason == null || reason.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rejection requires a reason.");
            }
            claim.reject();
            return appendHistoryAndRespond(claim, user, ClaimAction.REJECTED, ClaimStatus.UNDER_REVIEW, reason, null);
        }
        claim.approve();
        return appendHistoryAndRespond(claim, user, ClaimAction.APPROVED, ClaimStatus.UNDER_REVIEW, reason, null);
    }

    private ClaimResponse appendHistoryAndRespond(Claim claim, UserIdentity actor, ClaimAction action,
                                 ClaimStatus previousStatus, String details, Long requestId) {
        // Check the claim version before inserting the history row.
        claims.flush();
        history.save(new ClaimHistory(claim.getId(), actor.getId(), action,
                previousStatus, claim.getStatus(), details, requestId));
        return withHistory(claim);
    }

    private ClaimResponse withHistory(Claim claim) {
        List<ClaimResponse.HistoryEntry> timeline = history.findByClaimIdOrderByIdAsc(claim.getId()).stream()
                .map(event -> new ClaimResponse.HistoryEntry(event.getId(), event.getAction(),
                        event.getPreviousStatus(), event.getNextStatus(), event.getDetails(),
                        event.getRequestEventId(), event.getOccurredAt()))
                .toList();
        return response(claim, timeline);
    }

    private ClaimResponse response(Claim claim, List<ClaimResponse.HistoryEntry> timeline) {
        return new ClaimResponse(claim.getId(), claim.getReference(), claim.getClaimType(),
                claim.getIncidentDate(), claim.getIncidentDescription(), claim.getStatus(),
                claim.getAssignedStaffId(), claim.getCreatedAt(), claim.getUpdatedAt(), timeline);
    }

    private UserIdentity actor(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return identities.findByEmailIgnoreCase(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private UserIdentity requireRole(Principal principal, UserRole role) {
        UserIdentity user = actor(principal);
        if (user.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    private Claim load(UUID id) {
        return claims.findById(id).orElseThrow(this::missingClaim);
    }

    private Claim assignedClaim(UUID id, UserIdentity user) {
        Claim claim = load(id);
        if (!user.getId().equals(claim.getAssignedStaffId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the assigned officer can perform this action.");
        }
        return claim;
    }

    private ResponseStatusException missingClaim() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found.");
    }

    private void requireStatus(Claim claim, ClaimStatus expected) {
        if (claim.getStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The claim must be " + expected + ".");
        }
    }
}
