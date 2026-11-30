package com.melvin.claims.claim.controller;

import com.melvin.claims.claim.api.ClaimRequests;
import com.melvin.claims.claim.api.ClaimResponse;
import com.melvin.claims.claim.service.ClaimWorkflowService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ClaimController {
    private final ClaimWorkflowService workflow;

    public ClaimController(ClaimWorkflowService workflow) {
        this.workflow = workflow;
    }

    @Parameter(name = "X-CSRF-TOKEN",
            in = ParameterIn.HEADER,
            description = "Token returned by GET /api/csrf")
    @PostMapping("/claims")
    public ResponseEntity<ClaimResponse> submit(Principal principal, @Valid @RequestBody ClaimRequests.Submit body) {
        ClaimResponse claim = workflow.submit(principal, body);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(claim.id()).toUri();
        return ResponseEntity.created(location).body(claim);
    }

    @GetMapping("/claims")
    public List<ClaimResponse> myClaims(Principal principal) {
        return workflow.myClaims(principal);
    }

    @GetMapping("/staff/claims")
    public List<ClaimResponse> staffQueue(Principal principal) {
        return workflow.staffQueue(principal);
    }

    @GetMapping("/claims/{id}")
    public ClaimResponse detail(Principal principal, @PathVariable UUID id) {
        return workflow.detail(principal, id);
    }

    @PostMapping("/claims/{id}/pickup")
    public ClaimResponse pickup(Principal principal, @PathVariable UUID id) {
        return workflow.pickup(principal, id);
    }

    @PostMapping("/claims/{id}/information-requests")
    public ClaimResponse requestInformation(Principal principal, @PathVariable UUID id,
                                            @Valid @RequestBody ClaimRequests.Information body) {
        return workflow.requestInformation(principal, id, body.details());
    }

    @PostMapping("/claims/{id}/information-requests/{requestId}/response")
    public ClaimResponse reply(Principal principal, @PathVariable UUID id, @PathVariable Long requestId,
                               @Valid @RequestBody ClaimRequests.Information body) {
        return workflow.reply(principal, id, requestId, body.details());
    }

    @PostMapping("/claims/{id}/decision")
    public ClaimResponse decide(Principal principal, @PathVariable UUID id,
                                @Valid @RequestBody ClaimRequests.Decision body) {
        return workflow.decide(principal, id, body);
    }
}
