import { TestBed } from '@angular/core/testing';
import { DemoClaims } from './demo';

describe('claims demo workflow', () => {
  beforeEach(() => {
    localStorage.removeItem('claims-demo.v1');
    sessionStorage.removeItem('claims-demo.role');
  });

  it('submits, assigns and decides a claim and shows the claimant its history', () => {
    const store = TestBed.inject(DemoClaims);
    store.signIn('CLAIMANT');
    expect(store.visible().some(claim => claim.owner === 'another-claimant')).toBe(false);
    const claim = store.submit({type: 'MOTOR', date: '2026-11-20', description: 'Test incident'});
    expect(claim.status).toBe('SUBMITTED');
    expect(() => store.pickup(claim)).toThrow();
    store.signIn('CLAIMS_STAFF');
    store.pickup(claim);
    expect(() => store.pickup(claim)).toThrow();
    const assigned = store.visible().find(item => item.id === claim.id)!;
    expect(assigned.status).toBe('UNDER_REVIEW');
    store.decide(assigned, 'APPROVED', '');
    store.signIn('CLAIMANT');
    const completed = store.visible().find(item => item.id === claim.id)!;
    expect(completed.status).toBe('APPROVED');
    expect(completed.history.map(event => event.text)).toEqual(['Claim submitted', 'Assigned to Alex Tan', 'Approved']);
  });
});
