import { TestBed } from '@angular/core/testing';
import { CanActivateFn, GuardResult, Router, UrlTree, provideRouter } from '@angular/router';
import { firstValueFrom, isObservable, of } from 'rxjs';
import { SignedInUser } from '../models/auth';
import { AuthService } from '../services/auth';
import {
  approvedOrganizerGuard,
  adminGuard,
  organizerGuard,
  signedInGuard,
  studentGuard,
} from './auth.guards';

describe('authorization guards', () => {
  let restoredUser: SignedInUser | null;
  const authServiceStub = {
    restoreSession: () => of(restoredUser),
  };

  beforeEach(() => {
    restoredUser = null;
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authServiceStub },
      ],
    });
  });

  function invoke(guard: CanActivateFn): Promise<GuardResult> {
    const router = TestBed.inject(Router);
    const route = router.routerState.snapshot.root;
    const state = router.routerState.snapshot;
    const result = TestBed.runInInjectionContext(() => guard(route, state));

    if (isObservable(result)) {
      return firstValueFrom(result);
    }
    return Promise.resolve(result);
  }

  function createUser(role: SignedInUser['role']): SignedInUser {
    return {
      id: 5,
      fullName: 'Test User',
      email: 'test@example.com',
      role,
      createdAt: '2026-12-10T12:00:00Z',
      organization: null,
    };
  }

  it('redirects signed-out users to login', async () => {
    const decision = await invoke(signedInGuard);

    expect(decision).toBeInstanceOf(UrlTree);
    if (decision instanceof UrlTree) {
      expect(TestBed.inject(Router).serializeUrl(decision)).toBe('/login');
    }
  });

  it('allows any signed-in role through the signed-in guard', async () => {
    restoredUser = createUser('ADMIN');

    expect(await invoke(signedInGuard)).toBe(true);
  });

  it('allows students and redirects other roles to the public events page', async () => {
    restoredUser = createUser('STUDENT');
    expect(await invoke(studentGuard)).toBe(true);

    restoredUser = createUser('ORGANIZER');
    const decision = await invoke(studentGuard);
    expect(decision).toBeInstanceOf(UrlTree);
    if (decision instanceof UrlTree) {
      expect(TestBed.inject(Router).serializeUrl(decision)).toBe('/');
    }
  });

  it('allows organizers and redirects other roles to the public events page', async () => {
    restoredUser = createUser('ORGANIZER');
    expect(await invoke(organizerGuard)).toBe(true);

    restoredUser = createUser('STUDENT');
    const decision = await invoke(organizerGuard);
    expect(decision).toBeInstanceOf(UrlTree);
    if (decision instanceof UrlTree) {
      expect(TestBed.inject(Router).serializeUrl(decision)).toBe('/');
    }
  });

  it('only allows organizers with an approved organization to create events', async () => {
    restoredUser = {
      ...createUser('ORGANIZER'),
      organization: {
        id: 2,
        name: 'Approved Club',
        description: 'Student organization',
        approvalStatus: 'APPROVED',
      },
    };
    expect(await invoke(approvedOrganizerGuard)).toBe(true);

    restoredUser = {
      ...createUser('ORGANIZER'),
      organization: {
        id: 2,
        name: 'Pending Club',
        description: 'Student organization',
        approvalStatus: 'PENDING',
      },
    };
    const decision = await invoke(approvedOrganizerGuard);
    expect(decision).toBeInstanceOf(UrlTree);
    if (decision instanceof UrlTree) {
      expect(TestBed.inject(Router).serializeUrl(decision)).toBe('/');
    }

    restoredUser = createUser('STUDENT');
    expect(await invoke(approvedOrganizerGuard)).toBeInstanceOf(UrlTree);
  });

  it('allows admins and redirects other roles to the public events page', async () => {
    restoredUser = createUser('ADMIN');
    expect(await invoke(adminGuard)).toBe(true);

    restoredUser = createUser('ORGANIZER');
    const decision = await invoke(adminGuard);
    expect(decision).toBeInstanceOf(UrlTree);
    if (decision instanceof UrlTree) {
      expect(TestBed.inject(Router).serializeUrl(decision)).toBe('/');
    }
  });
});
