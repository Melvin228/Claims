import { TitleCasePipe } from '@angular/common';
import { Component, inject, input, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Claim, ClaimsApi, labels } from '../../api';

@Component({
  selector: 'app-claim-table',
  imports: [RouterLink, TitleCasePipe, MatButtonModule],
  templateUrl: './claim-table.html',
})
export class ClaimTable {
  readonly claims = input.required<Claim[]>();
  readonly pickup = input(false);
  readonly empty = input('No claims to show.');
  readonly error = signal('');
  private readonly store = inject(ClaimsApi);
  statusLabel(claim: Claim) {
    return this.store.user()?.role === 'CLAIMANT' && claim.status === 'SUBMITTED'
      ? 'Submitted'
      : labels[claim.status];
  }
  async assign(claim: Claim) {
    this.error.set('');
    try {
      await this.store.pickup(claim);
    } catch (error) {
      this.error.set((error as Error).message);
    }
  }
}
