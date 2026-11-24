import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { EventItem } from '../../models/event';

@Component({
  selector: 'app-event-card',
  imports: [DatePipe],
  templateUrl: './event-card.html',
  styleUrl: './event-card.scss',
})
export class EventCard {
  @Input({required : true}) event!: EventItem;
  @Output() apply = new EventEmitter<EventItem>();
  get isDeadlinePassed() : boolean{
    return new Date(this.event.applicationDeadline) < new Date();
  }
  onApplyClick() : void{
    this.apply.emit(this.event);
  }
}
