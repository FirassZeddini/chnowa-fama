import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { catchError, Observable, of, shareReplay, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AuthResponse,
  LoginCredentials,
  OrganizationRegistrationRequest,
  SignedInUser,
  StudentRegistrationRequest,
} from '../models/auth';
import {
  clearStoredAccessToken,
  getStoredAccessToken,
  storeAccessToken,
} from './auth-token-storage';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly signedInUser = signal<SignedInUser | null>(null);
  private sessionRestoreRequest: Observable<SignedInUser | null> | null = null;

  readonly user = this.signedInUser.asReadonly();
  readonly isSignedIn = computed(() => this.user() !== null);

  login(credentials: LoginCredentials): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiBaseUrl}/api/auth/login`, credentials)
      .pipe(tap((response) => this.acceptAuthResponse(response)));
  }

  registerStudent(request: StudentRegistrationRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiBaseUrl}/api/auth/register/student`, request)
      .pipe(tap((response) => this.acceptAuthResponse(response)));
  }

  registerOrganization(
    request: OrganizationRegistrationRequest,
  ): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(
        `${environment.apiBaseUrl}/api/auth/register/organization`,
        request,
      )
      .pipe(tap((response) => this.acceptAuthResponse(response)));
  }

  getAccessToken(): string | null {
    return getStoredAccessToken();
  }

  logout(): void {
    clearStoredAccessToken();
    this.signedInUser.set(null);
    this.sessionRestoreRequest = null;
  }

  restoreSession(): Observable<SignedInUser | null> {
    const user = this.signedInUser();
    if (user) {
      return of(user);
    }

    if (!getStoredAccessToken()) {
      return of(null);
    }

    if (!this.sessionRestoreRequest) {
      this.sessionRestoreRequest = this.http
        .get<SignedInUser>(`${environment.apiBaseUrl}/api/auth/me`)
        .pipe(
          tap((currentUser) => this.signedInUser.set(currentUser)),
          catchError((error: unknown) => {
            this.sessionRestoreRequest = null;
            if (error instanceof HttpErrorResponse && error.status === 401) {
              clearStoredAccessToken();
              this.signedInUser.set(null);
              return of(null);
            }
            return throwError(() => error);
          }),
          shareReplay({ bufferSize: 1, refCount: false }),
        );
    }

    return this.sessionRestoreRequest;
  }

  private acceptAuthResponse(response: AuthResponse): void {
    storeAccessToken(response.accessToken);
    this.signedInUser.set(response.user);
    this.sessionRestoreRequest = null;
  }
}
