import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse, SignedInUser } from '../models/auth';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth';

describe('AuthService session restoration', () => {
  let httpTestingController: HttpTestingController;

  const user: SignedInUser = {
    id: 5,
    fullName: 'Test Student',
    email: 'student@example.com',
    role: 'STUDENT',
    createdAt: '2026-12-10T12:00:00Z',
    organization: null,
  };

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('restores the signed-in user from the backend using the stored bearer token', async () => {
    sessionStorage.setItem('chnowa-fama.access-token', 'valid.session.token');
    const authService = TestBed.inject(AuthService);
    const restoredUser = firstValueFrom(authService.restoreSession());

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/me`,
    );
    expect(request.request.headers.get('Authorization')).toBe(
      'Bearer valid.session.token',
    );
    request.flush(user);

    await expect(restoredUser).resolves.toEqual(user);
    expect(authService.user()).toEqual(user);
  });

  it('clears an invalid token when the backend rejects session restoration', async () => {
    sessionStorage.setItem('chnowa-fama.access-token', 'expired.session.token');
    const authService = TestBed.inject(AuthService);
    const restoredUser = firstValueFrom(authService.restoreSession());

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/me`,
    );
    request.flush(
      { message: 'Authentication required' },
      { status: 401, statusText: 'Unauthorized' },
    );

    await expect(restoredUser).resolves.toBeNull();
    expect(sessionStorage.getItem('chnowa-fama.access-token')).toBeNull();
    expect(authService.user()).toBeNull();
  });

  it('does not call the backend when there is no stored token', async () => {
    const authService = TestBed.inject(AuthService);

    await expect(firstValueFrom(authService.restoreSession())).resolves.toBeNull();
    httpTestingController.expectNone(`${environment.apiBaseUrl}/api/auth/me`);
  });

  it('clears the user and stored token when logging out', () => {
    const authService = TestBed.inject(AuthService);
    const response: AuthResponse = {
      accessToken: 'valid.session.token',
      tokenType: 'Bearer',
      expiresInMs: 3600000,
      user,
    };

    authService.login({ email: user.email, password: 'test-password' }).subscribe();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/auth/login`)
      .flush(response);

    expect(authService.isSignedIn()).toBe(true);
    expect(authService.getAccessToken()).toBe('valid.session.token');

    authService.logout();

    expect(authService.user()).toBeNull();
    expect(authService.isSignedIn()).toBe(false);
    expect(authService.getAccessToken()).toBeNull();
    httpTestingController.expectNone(`${environment.apiBaseUrl}/api/auth/logout`);
  });
});
