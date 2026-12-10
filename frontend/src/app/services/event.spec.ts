import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { EventService } from './event';

describe('EventService', () => {
  let service: EventService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(EventService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('loads events from the configured backend API', () => {
    const events = [
      {
        id: 8,
        title: 'Student CTF',
        description: 'A cybersecurity event',
        category: 'CTF',
        price: 0,
        location: 'Tunis',
        applicationDeadline: '2027-03-01T23:59:00',
        startDate: '2027-03-10T09:00:00',
        createdAt: '2027-01-15T10:00:00',
        organization: { id: 4, name: 'Student Tech Club' },
      },
    ];
    let response: typeof events | undefined;

    service.getAll().subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events`,
    );
    expect(request.request.method).toBe('GET');
    request.flush(events);
    expect(response).toEqual(events);
  });

  it('loads one event by ID from the configured backend API', () => {
    const event = {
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
    let response: typeof event | undefined;

    service.getById(42).subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42`,
    );
    expect(request.request.method).toBe('GET');
    request.flush(event);
    expect(response).toEqual(event);
  });

  it('deletes an event by ID using the configured backend API', () => {
    let completed = false;
    service.delete(42).subscribe(() => (completed = true));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/events/42`,
    );
    expect(request.request.method).toBe('DELETE');
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(completed).toBe(true);
  });
});
