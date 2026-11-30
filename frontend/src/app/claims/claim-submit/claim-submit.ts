import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { ClaimsApi, Incident } from '../../api';

@Component({
  imports: [
    FormsModule,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
  ],
  templateUrl: './claim-submit.html',
})
export class ClaimSubmit {
  incident: Incident = { type: '', date: '', description: '' };
  readonly today = new Intl.DateTimeFormat('sv-SE').format(new Date());
  readonly error = signal('');
  private readonly store = inject(ClaimsApi);
  private readonly router = inject(Router);
  readonly busy = signal(false);

  async submit() {
    if (this.busy()) return;
    this.error.set('');
    if (!this.incident.type || !this.incident.date || !this.incident.description.trim()) return;
    if (this.incident.date > this.today) {
      this.error.set('Incident date cannot be in the future.');
      return;
    }
    this.busy.set(true);
    try {
      const claim = await this.store.submit({
        ...this.incident,
        description: this.incident.description.trim(),
      });
      await this.router.navigate(['/claims', claim.id]);
    } catch (error) {
      this.error.set((error as Error).message);
    } finally {
      this.busy.set(false);
    }
  }
}
