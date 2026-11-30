import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { ClaimsApi } from './api';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, MatButtonModule],
  template: `
    <header class="topbar">
      <div class="topbar-inner">
        <a class="brand" [routerLink]="home()"
          ><span class="brand-mark" aria-hidden="true">CW</span> Claims Workbench</a
        >
        @if (store.user(); as user) {
          <div class="account">
            <span>{{ user.name }}</span><button mat-button (click)="logout()">Sign out</button>
          </div>
        }
      </div>
    </header>
    <main class="shell"><router-outlet /></main>
  `,
})
export class App {
  readonly store = inject(ClaimsApi);
  private readonly router = inject(Router);
  home() {
    const user = this.store.user();
    return user ? (user.role === 'CLAIMANT' ? '/claims' : '/staff') : '/login';
  }
  logout() {
    this.store.signOut();
    void this.router.navigate(['/login']);
  }
}
