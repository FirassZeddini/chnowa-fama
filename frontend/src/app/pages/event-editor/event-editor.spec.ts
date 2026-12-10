import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { AuthService } from '../../services/auth';
import { authInterceptor } from '../../services/auth.interceptor';
import { environment } from '../../../environments/environment';
import { EventItem, EventResponse } from '../../models/event';
import { EventEditor } from './event-editor';
import { vi } from 'vitest';

describe('EventEditor', () => {
  let fixture: ComponentFixture<EventEditor>;
  let component: EventEditor;
  let httpTestingController: HttpTestingController;
  let routeId: string | null;

  const organizer = {
    id: 12,
    fullName: 'Organizer User',
    email: 'organizer@example.com',
    role: 'ORGANIZER' as const,
    createdAt: '2026-12-10T12:00:00Z',
    organization: {
      id: 3,
      name: 'Student Tech Club',
      description: 'A student club.',
      approvalStatus: 'APPROVED' as const,
    },
  };

  const existingEvent: EventItem = {
    id: 42,
    title: 'Student CTF',
    description: 'A cybersecurity event',
    category: 'CTF',
    imageUrl: 'https://example.com/ctf.jpg',
    price: 0,
    location: 'Tunis',
    applicationDeadline: '2027-03-01T10:00:00',
    startDate: '2027-03-10T09:00:00',
    endDate: '2027-03-10T17:00:00',
    createdAt: '2027-01-15T10:00:00',
    organization: { id: 3, name: 'Student Tech Club' },
  };

  const savedEvent: EventResponse = {
    id: 42,
    title: 'Student CTF',
    description: 'A cybersecurity event',
    category: 'CTF',
    imageUrl: 'https://example.com/ctf.jpg',
    price: 12.5,
    location: 'Tunis',
    applicationDeadline: '2027-03-01T10:00:00',
    startDate: '2027-03-10T09:00:00',
    endDate: '2027-03-10T17:00:00',
    createdAt: '2027-01-15T10:00:00',
    organizationId: 3,
  };

  async function createComponent(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [EventEditor],
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap(routeId === null ? {} : { id: routeId }),
            },
          },
        },
        { provide: AuthService, useValue: { user: () => organizer } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EventEditor);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  }

  function fillValidForm(): void {
    component.form.setValue({
      title: 'Student CTF',
      description: 'A cybersecurity event',
      category: 'CTF',
      imageUrl: 'https://example.com/ctf.jpg',
      price: 12.5,
      location: 'Tunis',
      applicationDeadline: '2027-03-01T10:00',
      startDate: '2027-03-10T09:00',
      endDate: '2027-03-10T17:00',
    });
  }

  beforeEach(() => {
    routeId = null;
    sessionStorage.setItem('chnowa-fama.access-token', 'organizer.jwt.token');
  });

  afterEach(() => {
    httpTestingController.verify();
    sessionStorage.clear();
  });

  it('creates an event with the backend DTO fields and shows success', async () => {
    await createComponent();
    fillValidForm();
    component.submit();

    const request = httpTestingController.expectOne(`${environment.apiBaseUrl}/api/events`);
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('Authorization')).toBe(
      'Bearer organizer.jwt.token',
    );
    expect(request.request.body).toEqual({
      title: 'Student CTF',
      description: 'A cybersecurity event',
      category: 'CTF',
      imageUrl: 'https://example.com/ctf.jpg',
      price: 12.5,
      location: 'Tunis',
      applicationDeadline: '2027-03-01T10:00',
      startDate: '2027-03-10T09:00',
      endDate: '2027-03-10T17:00',
    });

    request.flush(savedEvent, { status: 201, statusText: 'Created' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Event created successfully');
  });

  it('rejects invalid date order before sending a request', async () => {
    await createComponent();
    fillValidForm();
    component.form.controls.applicationDeadline.setValue('2027-03-11T10:00');
    component.submit();
    fixture.detectChanges();

    expect(component.form.hasError('deadlineAfterStart')).toBe(true);
    expect(fixture.nativeElement.textContent)
      .toContain('Application deadline must be before the event starts');
    httpTestingController.expectNone(`${environment.apiBaseUrl}/api/events`);
  });

  it('shows backend field validation errors', async () => {
    await createComponent();
    fillValidForm();
    component.submit();

    const request = httpTestingController.expectOne(`${environment.apiBaseUrl}/api/events`);
    request.flush(
      {
        message: 'Validation failed',
        fieldErrors: { title: 'Title must be at most 180 characters' },
      },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Validation failed');
    expect(fixture.nativeElement.textContent)
      .toContain('Title must be at most 180 characters');
  });

  it('loads and updates an existing event owned by the signed-in organization', async () => {
    routeId = '42';
    await createComponent();

    const loadRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42`,
    );
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Loading event');
    loadRequest.flush(existingEvent);
    fixture.detectChanges();

    expect(component.form.controls.title.value).toBe('Student CTF');
    component.form.controls.title.setValue('Updated Student CTF');
    component.submit();

    const updateRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42`,
    );
    expect(updateRequest.request.method).toBe('PUT');
    expect(updateRequest.request.body.title).toBe('Updated Student CTF');
    updateRequest.flush({ ...savedEvent, title: 'Updated Student CTF' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Event updated successfully');
  });

  it('does not show an edit form for another organization event', async () => {
    routeId = '42';
    await createComponent();

    const loadRequest = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42`,
    );
    loadRequest.flush({
      ...existingEvent,
      organization: { id: 99, name: 'Another Club' },
    });
    fixture.detectChanges();

    expect(component.pageError()).toContain('You can only edit events owned');
    expect(fixture.nativeElement.querySelector('form')).toBeNull();
    httpTestingController.expectNone({
      method: 'PUT',
      url: `${environment.apiBaseUrl}/api/events/42`,
    });
  });

  it('requires confirmation before deleting an owned event', async () => {
    routeId = '42';
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/events/42`)
      .flush(existingEvent);
    fixture.detectChanges();

    vi.spyOn(window, 'confirm').mockReturnValue(false);
    component.deleteEvent();

    expect(window.confirm).toHaveBeenCalledWith(
      'Delete this event? This action cannot be undone.',
    );
    httpTestingController.expectNone({
      method: 'DELETE',
      url: `${environment.apiBaseUrl}/api/events/42`,
    });
  });

  it('deletes an owned event after confirmation and shows success', async () => {
    routeId = '42';
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/events/42`)
      .flush(existingEvent);
    fixture.detectChanges();
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    component.deleteEvent();
    const request = httpTestingController.expectOne({
      method: 'DELETE',
      url: `${environment.apiBaseUrl}/api/events/42`,
    });
    expect(request.request.headers.get('Authorization')).toBe(
      'Bearer organizer.jwt.token',
    );
    request.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();

    expect(component.eventDeleted()).toBe(true);
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Event deleted successfully');
  });

  it('shows server errors when event deletion fails', async () => {
    routeId = '42';
    await createComponent();
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/events/42`)
      .flush(existingEvent);
    fixture.detectChanges();
    vi.spyOn(window, 'confirm').mockReturnValue(true);

    component.deleteEvent();
    httpTestingController
      .expectOne({
        method: 'DELETE',
        url: `${environment.apiBaseUrl}/api/events/42`,
      })
      .flush(
        { message: 'This event cannot be deleted while applications exist' },
        { status: 500, statusText: 'Server Error' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('This event cannot be deleted while applications exist');
    expect(component.eventDeleted()).toBe(false);
  });
});
