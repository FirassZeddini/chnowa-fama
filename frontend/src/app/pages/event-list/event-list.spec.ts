import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EventList } from './event-list';

describe('EventList', () => {
  let component: EventList;
  let fixture: ComponentFixture<EventList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EventList],
    }).compileComponents();

    fixture = TestBed.createComponent(EventList);
    component = fixture.componentInstance;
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
});
