package com.melvin.claims.claim.repository;

import com.melvin.claims.claim.persistence.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {
    List<Claim> findByClaimantIdOrderByCreatedAtDesc(UUID claimantId);
    List<Claim> findByAssignedStaffIdIsNullOrAssignedStaffIdOrderByCreatedAtDesc(UUID staffId);
}
