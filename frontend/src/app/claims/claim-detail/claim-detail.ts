import { DatePipe, TitleCasePipe } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Claim, ClaimsApi, labels } from '../../api';

// The HTTP store can load timeline entries separately. The local demo already has them.

@Component({
  imports: [
    RouterLink,
    DatePipe,
    TitleCasePipe,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './claim-detail.html',
})
export class ClaimDetail {
  readonly store = inject(ClaimsApi);
  readonly labels = labels;
  readonly error = signal('');
  readonly staff = computed(() => this.store.user()?.role === 'CLAIMS_STAFF');
  private readonly params = toSignal(inject(ActivatedRoute).paramMap);
  readonly loading = signal(false);
  readonly loadError = signal('');
  readonly claim = computed(() => {
    const id = this.params()?.get('id');
    const detail = this.store.detail();
    return detail?.id === id ? detail : undefined;
  });
  readonly requestingInformation = signal(false);

  constructor() {
    effect((onCleanup) => {
      const id = this.params()?.get('id');
      if (!id || !this.store.loadDetail) return;
      this.loading.set(true);
      this.loadError.set('');
      let active = true;
      onCleanup(() => {
        active = false;
      });
      void this.store
        .loadDetail(id)
        .catch((error: Error) => {
          if (active) this.loadError.set(error.message);
        })
        .finally(() => {
          if (active) this.loading.set(false);
        });
    });
  }

  reason = '';
  question = '';
  answer = '';
  readonly sendingAnswer = signal(false);

  readonly openRequest = computed(() => {
    const claim = this.claim();
    if (claim?.status !== 'AWAITING_INFORMATION') return undefined;

    const latest = claim.history.at(-1);
    return latest?.action === 'INFORMATION_REQUESTED' ? latest : undefined;
  });

  async provideInformation(claim: Claim, requestId: number) {
    const details = this.answer.trim();
    if (!details || this.sendingAnswer()) return;

    this.error.set('');
    this.sendingAnswer.set(true);

    try {
      await this.store.provideInformation(claim, requestId, details);
      this.answer = '';
    } catch (error) {
      this.error.set((error as Error).message);
    } finally {
      this.sendingAnswer.set(false);
    }
  }
  async assign(claim: Claim) {
    this.error.set('');
    try {
      await this.store.pickup(claim);
    } catch (error) {
      this.error.set((error as Error).message);
    }
  }
  async decide(claim: Claim, status: 'APPROVED' | 'REJECTED') {
    this.error.set('');
    try {
      await this.store.decide(claim, status, this.reason);
    } catch (error) {
      this.error.set((error as Error).message);
    }
  }

  async requestInformation(claim: Claim) {
    const question = this.question.trim();
    if (!question || this.requestingInformation()) return;

    this.error.set('');
    this.requestingInformation.set(true);

    try {
      await this.store.requestInformation(claim, question);
      this.question = '';
    } catch (error) {
      this.error.set((error as Error).message);
    } finally {
      this.requestingInformation.set(false);
    }
  }
}
