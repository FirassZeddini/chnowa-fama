import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Observable, Subject, of, throwError } from 'rxjs';

import { EventItem } from '../../models/event';
import { EventService } from '../../services/event';
import { EventList } from './event-list';

describe('EventList', () => {
  let component: EventList;
  let fixture: ComponentFixture<EventList>;
  let eventResponse: Observable<EventItem[]>;

  const eventServiceStub = {
    getAll: () => eventResponse,
  };

  const events: EventItem[] = [
    {
      id: 1,
      title: 'Capture the Flag: CyberQuest',
      description: 'Web security and crypto challenges.',
      category: 'CTF',
      price: 0,
      location: 'INSAT, Tunis',
      applicationDeadline: '2026-12-16T18:00:00',
      startDate: '2026-12-19T14:00:00',
      createdAt: '2026-11-18T09:30:00',
      organization: { id: 2, name: 'Securinets INSAT' },
    },
    {
      id: 2,
      title: 'A cleaner coast, together',
      description: 'Join a community beach cleanup.',
      category: 'VOLUNTEERING',
      price: 0,
      location: 'La Marsa',
      applicationDeadline: '2026-12-04T12:00:00',
      startDate: '2026-12-06T08:00:00',
      createdAt: '2026-11-15T16:45:00',
      organization: { id: 3, name: 'Tunisia Recyclage' },
    },
    {
      id: 3,
      title: 'Design the Future: UI/UX Jam',
      description: 'Create thoughtful digital experiences.',
      category: 'DESIGN',
      price: 25,
      location: 'ENIT, Tunis',
      applicationDeadline: '2026-12-15T23:59:00',
      startDate: '2026-12-18T14:00:00',
      createdAt: '2026-11-22T11:00:00',
      organization: { id: 4, name: 'Design Club ENIT' },
    },
  ];

  beforeEach(async () => {
    eventResponse = of(events);
    await TestBed.configureTestingModule({
      imports: [EventList],
      providers: [
        provideRouter([]),
        { provide: EventService, useValue: eventServiceStub },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(EventList);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('filters events by title, organization, and location text', () => {
    component.searchQuery.set('Securinets');
    expect(component.filteredEvents().map((event) => event.title)).toEqual([
      'Capture the Flag: CyberQuest',
    ]);

    component.searchQuery.set('La Marsa');
    expect(component.filteredEvents().map((event) => event.title)).toEqual([
      'A cleaner coast, together',
    ]);
  });

  it('filters by price and sorts upcoming events first', () => {
    component.selectedPrice.set('paid');
    expect(component.filteredEvents().every((event) => event.price > 0)).toBe(true);

    component.selectedPrice.set('all');
    component.selectedCategory.set('CTF');
    expect(component.filteredEvents().map((event) => event.category)).toEqual([
      'CTF',
    ]);

    component.selectedCategory.set('');
    component.sortOrder.set('soonest');
    expect(component.filteredEvents()[0].title).toBe('A cleaner coast, together');
  });

  it('shows a loading state until the event request finishes', () => {
    const pendingResponse = new Subject<EventItem[]>();
    eventResponse = pendingResponse;

    component.loadEvents();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="status"]')?.textContent)
      .toContain('Loading events');

    pendingResponse.next(events);
    pendingResponse.complete();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[role="status"]')).toBeNull();
    expect(fixture.nativeElement.querySelectorAll('app-event-card').length).toBe(3);
  });

  it('shows a clear error and retries the request', () => {
    eventResponse = throwError(() => new Error('Backend unavailable'));
    component.loadEvents();
    fixture.detectChanges();

    const errorState = fixture.nativeElement.querySelector('[role="alert"]');
    expect(errorState?.textContent).toContain('Could not load events');
    expect(errorState?.textContent).toContain('Try again');

    eventResponse = of(events);
    (errorState.querySelector('button') as HTMLButtonElement).click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')).toBeNull();
    expect(fixture.nativeElement.querySelectorAll('app-event-card').length).toBe(3);
  });
});
