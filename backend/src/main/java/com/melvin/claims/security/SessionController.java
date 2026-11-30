package com.melvin.claims.security;

import com.melvin.claims.identity.persistence.UserRole;
import com.melvin.claims.identity.repository.UserIdentityRepository;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.UUID;

@RestController
@Profile("test")
public class SessionController {
    private final UserIdentityRepository identities;

    public SessionController(UserIdentityRepository identities) {
        this.identities = identities;
    }

    @GetMapping("/api/me")
    public Identity me(Principal principal) {
        return identities.findByEmailIgnoreCase(principal.getName())
                .map(user -> new Identity(user.getId(), user.getEmail(), user.getRole()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @GetMapping("/api/csrf")
    public Csrf csrf(@Parameter(hidden = true) CsrfToken token) {
        return new Csrf(token.getHeaderName(), token.getToken());
    }

    public record Identity(UUID id, String email, UserRole role) {}
    public record Csrf(String headerName, String token) {}
}
