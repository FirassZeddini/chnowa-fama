import { Component, signal } from '@angular/core';
import { EventList } from './pages/event-list/event-list';

@Component({
  selector: 'app-root',
  imports: [EventList],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly title = signal('frontend');
}
