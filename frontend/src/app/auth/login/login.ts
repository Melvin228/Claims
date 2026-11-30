import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatCardModule } from '@angular/material/card';
import { Router } from '@angular/router';
import { ClaimsApi, Role } from '../../api';

@Component({
  imports: [FormsModule, MatButtonModule, MatButtonToggleModule, MatCardModule],
  templateUrl: './login.html',
})
export class DemoLogin {
  role: Role = 'CLAIMANT';
  readonly error = signal('');
  readonly busy = signal(false);
  private readonly store = inject(ClaimsApi);
  private readonly router = inject(Router);

  async enter() {
    if (this.busy()) return;
    this.error.set('');
    this.busy.set(true);

    try {
      await this.store.signIn(this.role);
      const role = this.store.user()?.role;
      if (!role) throw new Error('Sign-in did not return a user.');
      await this.router.navigate([role === 'CLAIMANT' ? '/claims' : '/staff']);
    } catch (error) {
      this.error.set((error as Error).message);
    } finally {
      this.busy.set(false);
    }
  }
}
