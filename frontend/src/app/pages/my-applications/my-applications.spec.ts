import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EventApplication } from '../../models/application';
import { authInterceptor } from '../../services/auth.interceptor';
import { environment } from '../../../environments/environment';
import { MyApplications } from './my-applications';

describe('MyApplications', () => {
  let fixture: ComponentFixture<MyApplications>;
  let component: MyApplications;
  let httpTestingController: HttpTestingController;

  const pendingApplication: EventApplication = {
    id: 21,
    studentId: 7,
    eventId: 42,
    status: 'PENDING',
    submittedAt: '2026-12-10T12:00:00',
  };

  const acceptedApplication: EventApplication = {
    id: 22,
    studentId: 7,
    eventId: 51,
    status: 'ACCEPTED',
    submittedAt: '2026-12-09T12:00:00',
  };

  async function createComponent(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [MyApplications],
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MyApplications);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  }

  beforeEach(() => {
    sessionStorage.setItem('chnowa-fama.access-token', 'student.jwt.token');
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('loads the student application list and allows pending withdrawal', async () => {
    await createComponent();
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Loading your applications');

    const loadRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/applications/me`,
    );
    expect(loadRequest.request.method).toBe('GET');
    expect(loadRequest.request.headers.get('Authorization')).toBe(
      'Bearer student.jwt.token',
    );
    loadRequest.flush([pendingApplication, acceptedApplication]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Event #42');
    expect(fixture.nativeElement.textContent).toContain('PENDING');
    expect(fixture.nativeElement.textContent).toContain('ACCEPTED');
    expect(fixture.nativeElement.querySelectorAll('.withdraw-button').length).toBe(1);

    component.withdraw(pendingApplication);
    const withdrawalRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/applications/21/withdraw`,
    );
    expect(withdrawalRequest.request.method).toBe('PATCH');
    withdrawalRequest.flush({ ...pendingApplication, status: 'WITHDRAWN' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('WITHDRAWN');
    expect(fixture.nativeElement.textContent).toContain('Application withdrawn');
    expect(fixture.nativeElement.querySelectorAll('.withdraw-button').length).toBe(0);
  });

  it('shows an error when the application list cannot be loaded', async () => {
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/applications/me`)
      .flush(
        { message: 'Please sign in again' },
        { status: 401, statusText: 'Unauthorized' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Please sign in again');
    expect(fixture.nativeElement.textContent).toContain('Try again');
  });

  it('shows a server conflict when an application cannot be withdrawn', async () => {
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/applications/me`)
      .flush([pendingApplication]);
    fixture.detectChanges();

    component.withdraw(pendingApplication);
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/applications/21/withdraw`)
      .flush(
        { message: 'Only pending applications can be withdrawn' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Only pending applications can be withdrawn');
    expect(component.applications()[0].status).toBe('PENDING');
  });
});
