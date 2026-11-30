import { Component, computed, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ClaimsApi } from '../../api';
import { ClaimTable } from '../claim-table/claim-table';

@Component({
  imports: [ClaimTable, MatCardModule],
  templateUrl: './staff-dashboard.html',
})
export class StaffDashboard {
  private readonly store = inject(ClaimsApi);
  readonly queue = computed(() => this.store.visible().filter((claim) => claim.officer === null));
  readonly assigned = computed(() =>
    this.store.visible().filter((claim) => claim.officer !== null),
  );
  readonly bars = computed(() => {
    const counts = [
      { label: 'Unassigned', count: this.queue().length },
      {
        label: 'In review',
        count: this.assigned().filter((claim) => claim.status === 'UNDER_REVIEW').length,
      },
      {
        label: 'Completed',
        count: this.assigned().filter(
          (claim) => claim.status === 'APPROVED' || claim.status === 'REJECTED',
        ).length,
      },
    ];
    const total = counts.reduce((sum, bar) => sum + bar.count, 0) || 1;
    return counts.map((bar) => ({ ...bar, percent: (bar.count * 100) / total }));
  });
}
