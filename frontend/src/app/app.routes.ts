import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { ClaimsApi, Role } from './api';
import { DemoLogin } from './auth/login/login';
import { ClaimDetail } from './claims/claim-detail/claim-detail';
import { ClaimList } from './claims/claim-list/claim-list';
import { ClaimSubmit } from './claims/claim-submit/claim-submit';
import { StaffDashboard } from './claims/staff-dashboard/staff-dashboard';

const allow =
  (role?: Role): CanActivateFn =>
  () => {
    const user = inject(ClaimsApi).user();
    const router = inject(Router);
    if (!user) return router.createUrlTree(['/login']);
    if (role && user.role !== role)
      return router.createUrlTree([user.role === 'CLAIMANT' ? '/claims' : '/staff']);
    return true;
  };

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: DemoLogin },
  { path: 'claims', component: ClaimList, canActivate: [allow('CLAIMANT')] },
  { path: 'claims/new', component: ClaimSubmit, canActivate: [allow('CLAIMANT')] },
  { path: 'claims/:id', component: ClaimDetail, canActivate: [allow()] },
  { path: 'staff', component: StaffDashboard, canActivate: [allow('CLAIMS_STAFF')] },
  { path: '**', redirectTo: 'login' },
];
