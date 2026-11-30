import { Injectable, signal } from '@angular/core';

export type Role = 'CLAIMANT' | 'CLAIMS_STAFF';

export type Status =
  'SUBMITTED' | 'UNDER_REVIEW' | 'AWAITING_INFORMATION' | 'APPROVED' | 'REJECTED';

export const labels: Record<Status, string> = {
  SUBMITTED: 'Unassigned',
  UNDER_REVIEW: 'In review',
  AWAITING_INFORMATION: 'Awaiting information',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
};

const actionLabels: Record<string, string> = {
  SUBMITTED: 'Claim submitted',
  PICKED_UP: 'Assigned to claims staff',
  INFORMATION_REQUESTED: 'Information requested',
  INFORMATION_PROVIDED: 'Information provided',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
};

interface Account {
  id: string;
  email: string;
  role: Role;
  name: string;
}

export interface Incident {
  type: string;
  date: string;
  description: string;
}

export interface Claim extends Incident {
  id: string;
  reference: string;
  officer: string | null;
  status: Status;
  history: { id: number; action: string; text: string; at: string; details?: string }[];
}

interface ApiClaim {
  id: string;
  reference: string;
  claimType: string;
  incidentDate: string;
  incidentDescription: string;
  assignedStaffId: string | null;
  status: Status;
  history: {
    id: number;
    action: string;
    occurredAt: string;
    details: string | null;
  }[];
}

interface Csrf {
  headerName: string;
  token: string;
}

const demoAccounts = {
  CLAIMANT: {
    email: 'claimant@example.test',
    password: 'claimant-demo',
  },
  CLAIMS_STAFF: {
    email: 'staff@example.test',
    password: 'staff-demo',
  },
} satisfies Record<Role, { email: string; password: string }>;

class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
  }
}

@Injectable({ providedIn: 'root' })
export class ClaimsApi {
  private readonly session = signal<Account | null>(null);
  readonly user = this.session.asReadonly();

  private readonly claims = signal<Claim[]>([]);
  readonly visible = this.claims.asReadonly();

  private readonly selected = signal<Claim | null>(null);
  readonly detail = this.selected.asReadonly();

  private authorization = '';

  async requestInformation(claim: Claim, details: string): Promise<Claim> {
    return this.write(`/api/claims/${claim.id}/information-requests`, { details }, claim.id);
  }

  async signIn(role: Role): Promise<Account> {
    this.signOut();
    const { email, password } = demoAccounts[role];
    let basicAuth = btoa(`${email}:${password}`);
    this.authorization = `Basic ${basicAuth}`;

    try {
      const identity = await this.request<Omit<Account, 'name'>>('/api/me');
      const account = { ...identity, name: identity.email };
      this.session.set(account);
      await this.refresh();
      return account;
    } catch (error) {
      this.signOut();
      throw error;
    }
  }

  signOut(): void {
    this.authorization = '';
    this.session.set(null);
    this.claims.set([]);
    this.selected.set(null);
  }

  async refresh(): Promise<void> {
    const user = this.user();
    if (!user) return;

    const path = user.role === 'CLAIMANT' ? '/api/claims' : '/api/staff/claims';
    const claims = await this.request<ApiClaim[]>(path);
    if (this.user() === user) this.claims.set(claims.map((claim) => this.fromApi(claim)));
  }

  async loadDetail(id: string): Promise<void> {
    const user = this.user();
    this.selected.set(null);
    const claim = await this.request<ApiClaim>(`/api/claims/${id}`);
    if (this.user() === user) this.selected.set(this.fromApi(claim));
  }

  submit(incident: Incident): Promise<Claim> {
    return this.write('/api/claims', {
      claimType: incident.type,
      incidentDate: incident.date,
      incidentDescription: incident.description,
    });
  }

  pickup(claim: Claim): Promise<Claim> {
    return this.write(`/api/claims/${claim.id}/pickup`, undefined, claim.id);
  }

  decide(claim: Claim, outcome: 'APPROVED' | 'REJECTED', reason: string): Promise<Claim> {
    return this.write(`/api/claims/${claim.id}/decision`, { outcome, reason }, claim.id);
  }

  provideInformation(claim: Claim, requestId: number, details: string): Promise<Claim> {
    return this.write(
      `/api/claims/${claim.id}/information-requests/${requestId}/response`,
      { details },
      claim.id,
    );
  }

  private async write(path: string, body?: object, claimId?: string): Promise<Claim> {
    try {
      const csrf = await this.request<Csrf>('/api/csrf');
      const response = await this.request<ApiClaim>(path, {
        method: 'POST',
        headers: {
          [csrf.headerName]: csrf.token,
          ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
        },
        body: body === undefined ? undefined : JSON.stringify(body),
      });

      const claim = this.fromApi(response);
      this.claims.update((current) =>
        current.some((item) => item.id === claim.id)
          ? current.map((item) => (item.id === claim.id ? claim : item))
          : [claim, ...current],
      );
      if (this.selected()?.id === claim.id) this.selected.set(claim);
      return claim;
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        const refreshes = [this.refresh()];
        if (claimId && this.selected()?.id === claimId) {
          refreshes.push(this.loadDetail(claimId));
        }
        await Promise.allSettled(refreshes);
      }
      throw error;
    }
  }

  private async request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers);
    headers.set('Accept', 'application/json');
    headers.set('Authorization', this.authorization);

    const response = await fetch(path, {
      ...options,
      headers,
      credentials: 'same-origin',
    });

    if (!response.ok) {
      const problem = await response.json().catch(() => null);
      const message = problem?.detail ?? problem?.message ?? `Request failed (${response.status}).`;
      throw new ApiError(response.status, message);
    }

    return response.json() as Promise<T>;
  }

  private fromApi(claim: ApiClaim): Claim {
    return {
      id: claim.id,
      reference: claim.reference,
      type: claim.claimType,
      date: claim.incidentDate,
      description: claim.incidentDescription,
      officer: claim.assignedStaffId,
      status: claim.status,
      history: claim.history.map((event) => ({
        id: event.id,
        action: event.action,
        text: actionLabels[event.action] ?? event.action,
        at: event.occurredAt,
        details: event.details ?? undefined,
      })),
    };
  }
}
