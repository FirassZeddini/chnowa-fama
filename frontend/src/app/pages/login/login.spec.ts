import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { AuthResponse } from '../../models/auth';
import { authInterceptor } from '../../services/auth.interceptor';
import { environment } from '../../../environments/environment';
import { Login } from './login';

@Component({ template: '' })
class HomePage {}

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let component: Login;
  let httpTestingController: HttpTestingController;

  const authResponse: AuthResponse = {
    accessToken: 'signed.jwt.token',
    tokenType: 'Bearer',
    expiresInMs: 86400000,
    user: {
      id: 7,
      fullName: 'Amine Ben Ali',
      email: 'amine@example.com',
      role: 'STUDENT',
      createdAt: '2026-12-10T12:00:00Z',
      organization: null,
    },
  };

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([{ path: '', component: HomePage }]),
      ],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('stores the signed-in user and redirects to the events home page', async () => {
    component.form.setValue({
      email: 'amine@example.com',
      password: 'StrongPass123!',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/login`,
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'amine@example.com',
      password: 'StrongPass123!',
    });
    expect(sessionStorage.getItem('chnowa-fama.access-token')).toBeNull();

    request.flush(authResponse);
    await fixture.whenStable();
    fixture.detectChanges();

    expect(TestBed.inject(Router).url).toBe('/');
    expect(sessionStorage.getItem('chnowa-fama.access-token')).toBe(
      authResponse.accessToken,
    );
    expect(component.authService.user()).toEqual(authResponse.user);
    expect(component.authService.isSignedIn()).toBe(true);
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Amine Ben Ali');

    TestBed.inject(HttpClient)
      .get(`${environment.apiBaseUrl}/api/auth/me`)
      .subscribe();
    const profileRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/me`,
    );
    expect(profileRequest.request.headers.get('Authorization')).toBe(
      `Bearer ${authResponse.accessToken}`,
    );
    profileRequest.flush(authResponse.user);
  });

  it('shows a clear error and leaves signed-in state empty when login is rejected', () => {
    component.form.setValue({
      email: 'amine@example.com',
      password: 'wrong-password',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/login`,
    );
    request.flush(
      { message: 'Invalid email or password' },
      { status: 401, statusText: 'Unauthorized' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Sign-in failed');
    expect(component.authService.user()).toBeNull();
    expect(component.authService.isSignedIn()).toBe(false);
    expect(sessionStorage.getItem('chnowa-fama.access-token')).toBeNull();
  });

  it('does not send invalid form values to the backend', () => {
    component.form.controls.email.setValue('not-an-email');
    component.form.controls.password.setValue('');
    component.submit();
    fixture.detectChanges();

    expect(component.form.invalid).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Enter a valid email address');
    expect(fixture.nativeElement.textContent).toContain('Password is required');
    httpTestingController.expectNone(`${environment.apiBaseUrl}/api/auth/login`);
  });
});
