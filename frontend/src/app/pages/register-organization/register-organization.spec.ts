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
import { RegisterOrganization } from './register-organization';

@Component({ template: '' })
class HomePage {}

describe('RegisterOrganization', () => {
  let fixture: ComponentFixture<RegisterOrganization>;
  let component: RegisterOrganization;
  let httpTestingController: HttpTestingController;

  const response: AuthResponse = {
    accessToken: 'organization.jwt.token',
    tokenType: 'Bearer',
    expiresInMs: 86400000,
    user: {
      id: 9,
      fullName: 'Sarra Trabelsi',
      email: 'sarra@example.com',
      role: 'ORGANIZER',
      createdAt: '2026-12-10T12:00:00Z',
      organization: {
        id: 3,
        name: 'Securinets INSAT',
        description: 'Student cybersecurity club organizing events.',
        approvalStatus: 'PENDING',
      },
    },
  };

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [RegisterOrganization],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: '', component: HomePage }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(RegisterOrganization);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('rejects mismatched passwords without sending a request', () => {
    component.form.setValue({
      fullName: 'Sarra Trabelsi',
      email: 'sarra@example.com',
      password: 'StrongPass123!',
      confirmPassword: 'DifferentPass123!',
      organizationName: 'Securinets INSAT',
      organizationDescription: 'Student cybersecurity club organizing events.',
    });
    component.submit();
    fixture.detectChanges();

    expect(component.form.hasError('passwordMismatch')).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Passwords do not match');
    httpTestingController.expectNone(
      `${environment.apiBaseUrl}/api/auth/register/organization`,
    );
  });

  it('creates a pending organization account and redirects to the events home page', async () => {
    component.form.setValue({
      fullName: 'Sarra Trabelsi',
      email: 'sarra@example.com',
      password: 'StrongPass123!',
      confirmPassword: 'StrongPass123!',
      organizationName: 'Securinets INSAT',
      organizationDescription: 'Student cybersecurity club organizing events.',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/register/organization`,
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      fullName: 'Sarra Trabelsi',
      email: 'sarra@example.com',
      password: 'StrongPass123!',
      organizationName: 'Securinets INSAT',
      organizationDescription: 'Student cybersecurity club organizing events.',
    });

    request.flush(response, { status: 201, statusText: 'Created' });
    await fixture.whenStable();
    fixture.detectChanges();

    expect(TestBed.inject(Router).url).toBe('/');
    expect(component.registrationComplete()).toBe(true);
    expect(component.accountPending()).toBe(true);
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('pending admin approval');
    expect(fixture.nativeElement.textContent)
      .toContain('cannot publish events until it is approved');
  });

  it('shows duplicate organization errors returned by the backend', () => {
    component.form.setValue({
      fullName: 'Sarra Trabelsi',
      email: 'sarra@example.com',
      password: 'StrongPass123!',
      confirmPassword: 'StrongPass123!',
      organizationName: 'Securinets INSAT',
      organizationDescription: 'Student cybersecurity club organizing events.',
    });
    component.submit();

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/auth/register/organization`,
    );
    request.flush(
      {
        message: 'An organization with this name already exists',
        fieldErrors: {},
      },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('An organization with this name already exists');
    expect(component.registrationComplete()).toBe(false);
  });
});
