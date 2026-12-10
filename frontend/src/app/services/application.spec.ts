import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import {
  EventApplication,
  OrganizerApplication,
} from '../models/application';
import { ApplicationService } from './application';

describe('ApplicationService', () => {
  let service: ApplicationService;
  let httpTestingController: HttpTestingController;

  const application: EventApplication = {
    id: 21,
    studentId: 7,
    eventId: 42,
    status: 'PENDING',
    submittedAt: '2026-12-10T12:00:00',
  };
  const organizerApplication: OrganizerApplication = {
    ...application,
    studentName: 'Test Student',
    studentEmail: 'student@example.com',
    eventTitle: 'Student CTF',
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ApplicationService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('submits an application to the selected event', () => {
    let response: EventApplication | undefined;
    service.applyToEvent(42).subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42/applications`,
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    request.flush(application, { status: 201, statusText: 'Created' });
    expect(response).toEqual(application);
  });

  it('loads the signed-in student applications', () => {
    let response: EventApplication[] | undefined;
    service.getMine().subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/applications/me`,
    );
    expect(request.request.method).toBe('GET');
    request.flush([application]);
    expect(response).toEqual([application]);
  });

  it('withdraws an application using the existing endpoint', () => {
    let response: EventApplication | undefined;
    service.withdraw(21).subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/applications/21/withdraw`,
    );
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toBeNull();
    request.flush({ ...application, status: 'WITHDRAWN' });
    expect(response?.status).toBe('WITHDRAWN');
  });

  it('loads applications for the signed-in organizer', () => {
    let response: OrganizerApplication[] | undefined;
    service.getForOrganizer().subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizer/applications`,
    );
    expect(request.request.method).toBe('GET');
    request.flush([organizerApplication]);
    expect(response).toEqual([organizerApplication]);
  });

  it('sends an accept or reject decision to the organizer endpoint', () => {
    let response: OrganizerApplication | undefined;
    service.decide(21, 'ACCEPTED').subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizer/applications/21/decision`,
    );
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ decision: 'ACCEPTED' });
    request.flush({ ...organizerApplication, status: 'ACCEPTED' });
    expect(response?.status).toBe('ACCEPTED');
  });
});
