import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { AuthResponse } from '../../models/auth';
import { environment } from '../../../environments/environment';
import { RegisterStudent } from './register-student';

@Component({ template: '' })
class HomePage {}

describe('RegisterStudent', () => {
  let fixture: ComponentFixture<RegisterStudent>;
  let component: RegisterStudent;
  let httpTestingController: HttpTestingController;

  const response: AuthResponse = {
    accessToken: 'student.jwt.token',
    tokenType: 'Bearer',
    expiresInMs: 86400000,
    user: {
      id: 8,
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
      imports: [RegisterStudent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: '', component: HomePage }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterStudent);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('creates a student account and redirects to the events home page', async () => {
    component.form.setValue({
      fullName: 'Amine Ben Ali',
      email: 'amine@example.com',
      password: 'StrongPass123!',
      confirmPassword: 'StrongPass123!',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/register/student`,
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      fullName: 'Amine Ben Ali',
      email: 'amine@example.com',
      password: 'StrongPass123!',
    });

    request.flush(response, { status: 201, statusText: 'Created' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(TestBed.inject(Router).url).toBe('/');
    expect(component.registrationComplete()).toBe(true);
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('student account has been created');
    expect(sessionStorage.getItem('chnowa-fama.access-token')).toBe(response.accessToken);
  });

  it('shows backend field errors clearly', () => {
    component.form.setValue({
      fullName: 'Existing Student',
      email: 'existing@example.com',
      password: 'StrongPass123!',
      confirmPassword: 'StrongPass123!',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/register/student`,
    );
    request.flush(
      {
        message: 'Validation failed',
        fieldErrors: { fullName: 'Full name is already in use' },
      },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Validation failed');
    expect(fixture.nativeElement.textContent).toContain('Full name is already in use');
    expect(component.registrationComplete()).toBe(false);
  });
});
