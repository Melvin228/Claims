# Coding agent instructions

Read [the architecture](docs/architecture.md) before changing claims behavior. Keep the implementation within the documented take-home scope and work on one runnable slice at a time.

- Use Java 25, Spring Boot MVC, JPA, PostgreSQL, Flyway, and Spring Security in the backend. Use a single Angular app for both roles.
- Put workflow rules in named service actions. Derive identity from authentication, enforce role and record-level permissions in the backend, and commit each state change with its history entry.
- Use request and response DTOs. Keep applied migrations intact and add a new migration for subsequent schema changes.
- Use synthetic data and keep credentials and claim descriptions out of logs. Restrict demo authentication data to the demo profile.
- Verify changed behavior through its normal entry point. Report the commands run, results, and any checks still pending. Update the architecture and README when behavior or startup changes.
- Suggest journal entries based on the actual exchange. Leave acceptance and verification to the candidate and preserve prior entries.

## Prompts to use during the sprint

**Backend slice.** Read the architecture. Implement claim submission, claimant detail and the staff queue. Include Flyway migrations and tests for claimant ownership. Run the targeted tests and report the result.

**Workflow slice.** Implement pickup, information request and reply, then decision. Enforce actor, assignment and state rules. Test the full workflow and two competing pickups against PostgreSQL. Confirm that the losing pickup produces no history entry.

**Frontend slice.** Connect My Claims and Staff Queue to the existing API. Show server validation messages and refresh claim details after a successful action or a stale-action conflict. Verify the primary demo path.
