package com.melvin.claims.claim.api;

import com.melvin.claims.claim.persistence.ClaimType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class ClaimRequests {
    private ClaimRequests() {}

    public record Submit(@NotNull ClaimType claimType, @NotNull @PastOrPresent LocalDate incidentDate,
                         @NotBlank @Size(max = 2000) String incidentDescription) {}

    public record Information(@NotBlank @Size(max = 2000) String details) {}

    public enum Outcome { APPROVED, REJECTED }
    public record Decision(@NotNull Outcome outcome, @Size(max = 2000) String reason) {}
}
