import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { RouterLink } from '@angular/router';
import { ClaimsApi } from '../../api';
import { ClaimTable } from '../claim-table/claim-table';

@Component({
  imports: [RouterLink, MatButtonModule, MatCardModule, ClaimTable],
  templateUrl: './claim-list.html',
})
export class ClaimList {
  readonly store = inject(ClaimsApi);
}
