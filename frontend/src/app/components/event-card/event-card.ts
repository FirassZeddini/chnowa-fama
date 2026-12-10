import { DatePipe } from '@angular/common';
import { Component, Input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EventItem } from '../../models/event';

@Component({
  selector: 'app-event-card',
  imports: [DatePipe, RouterLink],
  templateUrl: './event-card.html',
  styleUrl: './event-card.scss',
})
export class EventCard {
  @Input({required : true}) event!: EventItem;
  get isDeadlinePassed() : boolean{
    return new Date(this.event.applicationDeadline) < new Date();
  }
}
