import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { OrganizerApplication } from '../../models/application';
import { authInterceptor } from '../../services/auth.interceptor';
import { OrganizerApplications } from './organizer-applications';

describe('OrganizerApplications', () => {
  let fixture: ComponentFixture<OrganizerApplications>;
  let component: OrganizerApplications;
  let httpTestingController: HttpTestingController;

  const pendingApplication: OrganizerApplication = {
    id: 21,
    studentId: 7,
    studentName: 'Test Student',
    studentEmail: 'student@example.com',
    eventId: 42,
    eventTitle: 'Student CTF',
    status: 'PENDING',
    submittedAt: '2026-12-10T12:00:00',
  };

  async function createComponent(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [OrganizerApplications],
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(OrganizerApplications);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  }

  beforeEach(() => {
    sessionStorage.setItem('chnowa-fama.access-token', 'organizer.jwt.token');
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('shows event and student details and updates the status after acceptance', async () => {
    await createComponent();
    const loadRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizer/applications`,
    );
    expect(loadRequest.request.method).toBe('GET');
    expect(loadRequest.request.headers.get('Authorization')).toBe(
      'Bearer organizer.jwt.token',
    );
    loadRequest.flush([pendingApplication]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Student CTF');
    expect(fixture.nativeElement.textContent).toContain('Test Student');
    expect(fixture.nativeElement.querySelectorAll('.accept-button').length).toBe(1);
    expect(fixture.nativeElement.querySelectorAll('.reject-button').length).toBe(1);

    component.review(pendingApplication, 'ACCEPTED');
    const decisionRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizer/applications/21/decision`,
    );
    expect(decisionRequest.request.method).toBe('PATCH');
    expect(decisionRequest.request.body).toEqual({ decision: 'ACCEPTED' });
    decisionRequest.flush({ ...pendingApplication, status: 'ACCEPTED' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('ACCEPTED');
    expect(fixture.nativeElement.textContent).toContain('Application accepted.');
    expect(fixture.nativeElement.querySelectorAll('.accept-button').length).toBe(0);
    expect(fixture.nativeElement.querySelectorAll('.reject-button').length).toBe(0);
  });

  it('keeps an application pending and shows the server error when review fails', async () => {
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/organizer/applications`)
      .flush([pendingApplication]);
    fixture.detectChanges();

    component.review(pendingApplication, 'REJECTED');
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/organizer/applications/21/decision`)
      .flush(
        { message: 'Only pending applications can be reviewed' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Only pending applications can be reviewed');
    expect(component.applications()[0].status).toBe('PENDING');
  });
});
