package com.melvin.claims.security;

import com.melvin.claims.identity.persistence.UserIdentity;
import com.melvin.claims.identity.persistence.UserRole;
import com.melvin.claims.identity.repository.UserIdentityRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@Profile("test")
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)  {
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET,
                                "/actuator/health", "/actuator/health/**",
                                "/actuator/info",
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs", "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers("/api/staff/**")
                        .hasRole(UserRole.CLAIMS_STAFF.name())
                        .requestMatchers(HttpMethod.GET, "/api/claims")
                        .hasRole(UserRole.CLAIMANT.name())
                        .requestMatchers(HttpMethod.POST, "/api/claims")
                        .hasRole(UserRole.CLAIMANT.name())
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserIdentityRepository identities) {
        return email -> identities.findByEmailIgnoreCase(email)
                .map(identity -> User.withUsername(identity.getEmail())
                        .password(identity.getPasswordHash())
                        .roles(identity.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }

    @Bean
    ApplicationRunner seedDemoUsers(UserIdentityRepository identities, PasswordEncoder encoder) {
        return args -> {
                seed(identities, encoder, "claimant@example.test", "claimant-demo", UserRole.CLAIMANT);
            seed(identities, encoder, "staff@example.test", "staff-demo", UserRole.CLAIMS_STAFF);
        };
    }

    private void seed(UserIdentityRepository identities, PasswordEncoder encoder,
                      String email, String password, UserRole role) {
        if (identities.findByEmailIgnoreCase(email).isEmpty()) {
            identities.save(new UserIdentity(email, encoder.encode(password), role));
        }
    }
}