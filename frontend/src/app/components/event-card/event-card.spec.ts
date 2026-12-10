import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { EventItem } from '../../models/event';
import { EventCard } from './event-card';

describe('EventCard', () => {
  let component: EventCard;
  let fixture: ComponentFixture<EventCard>;

  const mockEvent: EventItem = {
    id: 1,
    title: 'Sample Campus Workshop',
    description: 'Introductory hands-on session for students.',
    category: 'WORKSHOP',
    price: 0,
    location: 'Tunis',
    applicationDeadline: '2099-12-31T23:59:00',
    startDate: '2100-01-05T10:00:00',
    createdAt: '2026-12-01T09:00:00',
    organization: { id: 1, name: 'Student Tech Club' },
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EventCard],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(EventCard);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('event', mockEvent);
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('opens event details from the card action so the student can apply there', () => {
    fixture.detectChanges();
    const applyLink = fixture.nativeElement.querySelector(
      'a.apply-button',
    ) as HTMLAnchorElement;

    expect(applyLink.textContent).toContain('View & apply');
    expect(applyLink.getAttribute('href')).toBe('/events/1');
  });
});
