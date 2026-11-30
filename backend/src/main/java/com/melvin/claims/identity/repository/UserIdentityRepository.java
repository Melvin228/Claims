package com.melvin.claims.identity.repository;

import com.melvin.claims.identity.persistence.UserIdentity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserIdentityRepository extends JpaRepository<UserIdentity, UUID> {
    Optional<UserIdentity> findByEmailIgnoreCase(@Param("email") String email);
}
