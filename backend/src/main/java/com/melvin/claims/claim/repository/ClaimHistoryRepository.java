package com.melvin.claims.claim.repository;

import com.melvin.claims.claim.persistence.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {
    List<ClaimHistory> findByClaimIdOrderByIdAsc(UUID claimId);
    Optional<ClaimHistory> findFirstByClaimIdOrderByIdDesc(UUID claimId);
}
