# Claims Workbench frontend

Angular 21 and Angular Material. Use a supported Node.js release such as Node 22.12+ on the 22.x line or Node 24.x.

```bash
npm ci
npm start
```

Open http://localhost:4200. Use the demo role switch to sign in. Submit an incident as the claimant, switch to claims staff to pick it up and record a decision, then return as the claimant to see the status and timeline. The dashboard groups the unassigned queue and the signed-in officer's in-review and completed claims. Completed includes approvals and rejections.

This is a browser-only prototype with synthetic data. Claims persist in local storage and the selected role persists in session storage. Use synthetic incident descriptions. The role switch is a demo shortcut. In the Spring Boot integration the server authenticates the user, returns the role, enforces ownership, and controls concurrent pickup. The browser adapter lives in `src/app/demo.ts`. The HTTP integration and request-more-information flow are pending.

Run `npm run build` and `npm test -- --watch=false` to verify the frontend.
