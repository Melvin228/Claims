# Claims workbench architecture

## Scope and boundaries

Use one Spring Boot MVC application with claim, security, and persistence code in the same deployable unit. Angular serves My Claims and Staff Queue from one codebase. PostgreSQL is the source of truth. One claim record and reference link claimant self-service to the staff queue. Authentication supplies the actor identity.

Start with a single demo market. Workload visibility comes from queue filters and status counts. A future regional rollout needs scoped officer access by market, market-specific rules, and liability reporting by currency. Attachments, notifications, payout execution, policy integrations, and a dedicated manager dashboard are deferred.

## Workflow

| Action | Authorized actor | Required state | Result |
|---|---|---|---|
| Submit | Claimant | New record | SUBMITTED |
| Pick up | Officer | SUBMITTED and unassigned | UNDER_REVIEW and assigned to actor |
| Request information | Assigned officer | UNDER_REVIEW | AWAITING_INFORMATION |
| Provide information | Claim owner | AWAITING_INFORMATION with an open request | UNDER_REVIEW |
| Record decision | Assigned officer | UNDER_REVIEW | APPROVED or REJECTED |

Allow one open information request per claim in the prototype. Require a question, a reply, and a rejection reason in their respective actions. Approval records the decision. A future payout integration would track payment status separately.

## Data and transactions

- **Claim** stores an ID, unique reference, claimant ID, nullable officer ID, claim type, incident date and description, status, JPA version, and timestamps.
- **Claim history** stores claim ID, actor ID, action, previous and next status where applicable, event timestamp, and claimant-visible action details. Keep responses linked to the request they answer. Expose only the timeline fields intended for the caller.
- **Demo identities** supply stable IDs and roles. Resolve acting user IDs on the server.

Named actions in `ClaimWorkflowService` load the claim, check permissions and state, mutate it, and append history inside one transaction. JPA optimistic locking detects competing updates. A losing transaction rolls back its claim and history writes. Return HTTP 409 for a stale or otherwise invalid transition. Use Flyway for schema changes.

## Proposed API contract

| Method and route | Purpose |
|---|---|
| `POST /api/claims` | Submit an incident and return 201 with the claim reference |
| `GET /api/claims` | List claims owned by the current claimant |
| `GET /api/claims/{id}` | Read a claim and its timeline with role and ownership checks |
| `GET /api/staff/claims` | Filter the queue by status and assignment |
| `POST /api/claims/{id}/pickup` | Assign to the authenticated officer |
| `POST /api/claims/{id}/information-requests` | Ask a question |
| `POST /api/claims/{id}/information-requests/{requestId}/response` | Reply to the open request |
| `POST /api/claims/{id}/decision` | Record approval or rejection |

Return 400 for malformed or invalid payloads, 401 for unauthenticated requests, 403 for disallowed roles or actions, and 404 for missing claims or claims outside a claimant's visibility. Return the updated claim from successful workflow actions. Angular refreshes state after a conflict and uses the latest server response to enable actions.

## REST and messaging

REST confirms each action immediately. PostgreSQL holds the workflow state between actions and the frontend fetches current state on refresh. For a future integration, an approved decision could create a durable payout job in the same transaction. A worker would use a stable payment reference and reconcile ambiguous results before retrying. Kafka becomes relevant if independent systems need to consume or replay settlement events. A future attachment feature can upload over HTTP and publish an event referencing the stored file for processing.

## Verification and follow-up

Verify the complete claimant–officer workflow, cross-claimant isolation, invalid transitions, and competing pickup. Check that a successful action creates one history entry and a failed action creates none. For exposure reporting, capture an explicit estimate and currency, total open exposure by currency, and count claims with missing estimates separately.
