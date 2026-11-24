import { Component, inject } from '@angular/core';
import { EventCard } from '../../components/event-card/event-card';
import { EventService } from '../../services/event';

@Component({
  selector: 'app-event-list',
  imports: [EventCard],
  templateUrl: './event-list.html',
  styleUrl: './event-list.scss',
})
export class EventList {
  private eventService = inject(EventService);
  events = this.eventService.events;
}
