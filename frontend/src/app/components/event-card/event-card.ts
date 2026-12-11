import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EventItem } from '../../models/event';
import { EventDeadlineStatusPipe } from '../../pipes/event-deadline-status.pipe';

@Component({
  selector: 'app-event-card',
  imports: [DatePipe, EventDeadlineStatusPipe, RouterLink],
  templateUrl: './event-card.html',
  styleUrl: './event-card.scss',
})
export class EventCard {
  @Input({ required: true }) event!: EventItem;
  @Input() isSaved = false;
  @Output() readonly savedChange = new EventEmitter<number>();

  get isDeadlinePassed(): boolean {
    return new Date(this.event.applicationDeadline) < new Date();
  }

  toggleSaved(): void {
    this.savedChange.emit(this.event.id);
  }
}
