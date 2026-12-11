import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { EventCard } from '../../components/event-card/event-card';
import { Hero } from '../../components/hero/hero';
import { EventItem } from '../../models/event';
import { EventService } from '../../services/event';

@Component({
  selector: 'app-event-list',
  imports: [EventCard, Hero],
  templateUrl: './event-list.html',
  styleUrl: './event-list.scss',
})
export class EventList implements OnInit {
  private eventService = inject(EventService);
  readonly events = signal<EventItem[]>([]);
  readonly categories = computed(() =>
    [...new Set(this.events().map((event) => event.category))].sort(),
  );
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly searchQuery = signal('');
  readonly selectedCategory = signal('');
  readonly selectedPrice = signal('all');
  readonly sortOrder = signal<'soonest' | 'newest'>('soonest');
  readonly showSavedOnly = signal(false);
  readonly savedEventIds = signal<number[]>(this.readSavedEventIds());

  ngOnInit(): void {
    this.loadEvents();
  }

  loadEvents(): void {
    this.isLoading.set(true);
    this.loadError.set(null);

    this.eventService
      .getAll()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (events) => this.events.set(events),
        error: () =>
          this.loadError.set(
            'Could not load events. Check your connection and try again.',
          ),
      });
  }

  readonly filteredEvents = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    const category = this.selectedCategory();
    const price = this.selectedPrice();
    const sortOrder = this.sortOrder();
    const showSavedOnly = this.showSavedOnly();
    const savedEventIds = new Set(this.savedEventIds());

    return this.events()
      .filter((event) => {
        const searchableText = [
          event.title,
          event.description,
          event.organization.name,
          event.location,
        ]
          .join(' ')
          .toLowerCase();

        return (
          (!query || searchableText.includes(query)) &&
          (!category || event.category === category) &&
          (!showSavedOnly || savedEventIds.has(event.id)) &&
          (price === 'all' ||
            (price === 'free' && event.price === 0) ||
            (price === 'paid' && event.price > 0))
        );
      })
      .sort((first, second) => {
        if (sortOrder === 'newest') {
          return (
            new Date(second.createdAt).getTime() -
            new Date(first.createdAt).getTime()
          );
        }

        return (
          new Date(first.startDate).getTime() -
          new Date(second.startDate).getTime()
        );
      });
  });

  onSavedChange(eventId: number): void {
    const savedIds = new Set(this.savedEventIds());
    if (savedIds.has(eventId)) {
      savedIds.delete(eventId);
    } else {
      savedIds.add(eventId);
    }

    const nextSavedIds = [...savedIds];
    this.savedEventIds.set(nextSavedIds);

    try {
      localStorage.setItem(
        'chnowa-fama:saved-events',
        JSON.stringify(nextSavedIds),
      );
    } catch {
      // Keep saved events available for this session if browser storage is disabled.
    }
  }

  private readSavedEventIds(): number[] {
    try {
      const savedIds: unknown = JSON.parse(
        localStorage.getItem('chnowa-fama:saved-events') ?? '[]',
      );
      return Array.isArray(savedIds)
        ? savedIds.filter((id): id is number => Number.isInteger(id) && id > 0)
        : [];
    } catch {
      return [];
    }
  }

  onSavedFilterChange(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.showSavedOnly.set(target.checked);
    }
  }

  onSearch(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.searchQuery.set(target.value);
    }
  }

  onCategoryChange(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLSelectElement) {
      this.selectedCategory.set(target.value);
    }
  }

  onPriceChange(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLSelectElement) {
      this.selectedPrice.set(target.value);
    }
  }

  onSortChange(event: Event): void {
    const target = event.target;
    if (
      target instanceof HTMLSelectElement &&
      (target.value === 'soonest' || target.value === 'newest')
    ) {
      this.sortOrder.set(target.value);
    }
  }
}
