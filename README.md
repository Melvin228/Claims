# Claims Workbench

Take-home prototype for motor and property claims. Claimants submit and track claims. Officers use a shared queue to pick up claims, request information, and record decisions.

This repository documentation is a starting point. The startup commands below describe the planned scaffold and must be verified against the implementation before submission.

## Local setup

Prerequisites are Java 25, Docker with Compose, and a Node.js version compatible with the Angular version pinned in the frontend. The planned repository includes a Maven wrapper, a root `compose.yaml` with service `db`, and an Angular dev proxy for `/api`.

From the repository root, start PostgreSQL and the backend:

```bash
docker compose up -d db
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

In a separate terminal from the repository root:

```bash
cd frontend
npm ci
npm start
```

Open <http://localhost:4200>. The proxy forwards API calls to port 8081. On Windows, use `mvnw.cmd` from the backend directory. Before submission, add the actual demo credentials here and confirm the demo profile starts with synthetic accounts only.

## Demo

1. Sign in as a claimant. Submit a motor claim and note its reference.
2. Sign in as an officer. Find the claim in the unassigned queue, pick it up, and request more information.
3. Return as the claimant. Open the request and submit a response.
4. Return as the officer. Approve or reject the claim and record the decision.
5. Return as the claimant. Confirm the decision appears in the claim detail and timeline. If a screen is incomplete, demonstrate the corresponding action via the API.

## Verification

Run `./mvnw verify` in `backend/` with Docker running for PostgreSQL integration tests. Before handing over the repository, follow the setup from a clean checkout and record the actual test results in the journal.

See [architecture](docs/architecture.md), [agent instructions](AGENTS.md), and the [AI working journal](docs/ai-journal.md).
