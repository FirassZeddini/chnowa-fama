import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { BehaviorSubject, Observable, Subject, throwError } from 'rxjs';
import { EventApplication } from '../../models/application';
import { EventItem } from '../../models/event';
import { AuthService } from '../../services/auth';
import { EventService } from '../../services/event';
import { authInterceptor } from '../../services/auth.interceptor';
import { environment } from '../../../environments/environment';
import { EventDetail } from './event-detail';

describe('EventDetail', () => {
  let fixture: ComponentFixture<EventDetail>;
  let routeParams: BehaviorSubject<ReturnType<typeof convertToParamMap>>;
  let eventResponse: Observable<EventItem>;
  let requestedId: number | undefined;
  let currentUser: {
    id: number;
    fullName: string;
    email: string;
    role: 'STUDENT';
    createdAt: string;
    organization: null;
  } | null;
  let httpTestingController: HttpTestingController;

  const event: EventItem = {
    id: 42,
    title: 'Student CTF',
    description: 'A cybersecurity event',
    category: 'CTF',
    price: 0,
    location: 'Tunis',
    applicationDeadline: '2027-03-01T23:59:00',
    startDate: '2027-03-10T09:00:00',
    createdAt: '2027-01-15T10:00:00',
    organization: { id: 4, name: 'Student Tech Club' },
  };

  const eventServiceStub = {
    getById: (id: number) => {
      requestedId = id;
      return eventResponse;
    },
  };

  async function createComponent(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [EventDetail],
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: ActivatedRoute, useValue: { paramMap: routeParams.asObservable() } },
        { provide: EventService, useValue: eventServiceStub },
        {
          provide: AuthService,
          useValue: {
            user: () => currentUser,
            isSignedIn: () => currentUser !== null,
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EventDetail);
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  }

  beforeEach(() => {
    routeParams = new BehaviorSubject(convertToParamMap({ id: '42' }));
    eventResponse = new Subject<EventItem>();
    requestedId = undefined;
    currentUser = null;
    sessionStorage.setItem('chnowa-fama.access-token', 'student.jwt.token');
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('uses the route ID to request the event and shows loading before it arrives', async () => {
    await createComponent();

    expect(requestedId).toBe(42);
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Loading event');

    (eventResponse as Subject<EventItem>).next(event);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('h1')?.textContent).toContain('Student CTF');
    expect(fixture.nativeElement.textContent).toContain('Student Tech Club');
    expect(fixture.nativeElement.textContent).toContain('Tunis');
  });

  it('shows not-found when the backend returns 404', async () => {
    eventResponse = throwError(() => new HttpErrorResponse({ status: 404 }));
    await createComponent();

    expect(fixture.nativeElement.textContent).toContain('Event not found');
  });

  it('shows an error state for other backend failures', async () => {
    eventResponse = throwError(() => new HttpErrorResponse({ status: 503 }));
    await createComponent();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Could not load this event');
  });

  it('treats an invalid route ID as not-found without calling the API', async () => {
    routeParams.next(convertToParamMap({ id: 'invalid' }));
    await createComponent();

    expect(requestedId).toBeUndefined();
    expect(fixture.nativeElement.textContent).toContain('Event not found');
  });

  it('lets a signed-in student apply and shows the submitted state', async () => {
    currentUser = {
      id: 7,
      fullName: 'Student User',
      email: 'student@example.com',
      role: 'STUDENT',
      createdAt: '2026-12-10T12:00:00',
      organization: null,
    };
    await createComponent();
    (eventResponse as Subject<EventItem>).next(event);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Apply to event');
    const component = fixture.componentInstance;
    component.applyToEvent();
    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42/applications`,
    );
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('Authorization')).toBe(
      'Bearer student.jwt.token',
    );
    request.flush(
      {
        id: 21,
        studentId: 7,
        eventId: 42,
        status: 'PENDING',
        submittedAt: '2026-12-10T12:00:00',
      } satisfies EventApplication,
      { status: 201, statusText: 'Created' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain(
      'Your application was submitted.',
    );
    expect(fixture.nativeElement.textContent).toContain('View My Applications');
  });

  it('shows API errors when a student cannot apply', async () => {
    currentUser = {
      id: 7,
      fullName: 'Student User',
      email: 'student@example.com',
      role: 'STUDENT',
      createdAt: '2026-12-10T12:00:00',
      organization: null,
    };
    await createComponent();
    (eventResponse as Subject<EventItem>).next(event);
    fixture.detectChanges();
    fixture.componentInstance.applyToEvent();

    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/events/42/applications`)
      .flush(
        { message: 'You have already applied to this event' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('You have already applied to this event');
  });
});
