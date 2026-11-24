import { computed, Injectable, signal } from '@angular/core';
import { Observable, of } from 'rxjs';
import { EventItem, EventRequest } from '../models/event';

@Injectable({
  providedIn: 'root',
})
export class EventService {
  private readonly currentOrganization = {
    id: 1,
    name: "GDC FST"
  }; //Fake organization as logged in account

  private readonly _events = signal<EventItem[]>([
    {
      id: 1,
      title: 'FST Hackathon 2026',
      description: '24 hours of coding to build a solution for a real problem.',
      category: 'HACKATHON',
      imageUrl: 'https://picsum.photos/seed/hackathon/600/300',
      price: 0,
      location: 'FST, Tunis',
      applicationDeadline: '2026-12-10T23:59:00',
      startDate: '2026-12-15T09:00:00',
      endDate: '2026-12-16T09:00:00',
      createdAt: '2026-11-20T10:00:00',
      organization: { id: 1, name: 'GDSC FST' },
    },
    {
      id: 2,
      title: 'Capture The Flag: Beginners',
      description: 'Introduction to CTFs with guided challenges.',
      category: 'CTF',
      imageUrl: 'https://picsum.photos/seed/ctf/600/300',
      price: 10,
      location: 'Online',
      applicationDeadline: '2026-12-05T18:00:00',
      startDate: '2026-12-07T14:00:00',
      createdAt: '2026-11-18T09:30:00',
      organization: { id: 2, name: 'Cyber Club' },
    },
    {
      id: 3,
      title: 'Beach Cleanup Day',
      description: 'Volunteers needed to clean the beach and raise awareness.',
      category: 'VOLUNTEERING',
      price: 0,
      location: 'La Marsa',
      applicationDeadline: '2026-12-01T12:00:00',
      startDate: '2026-12-03T08:00:00',
      createdAt: '2026-11-15T16:45:00',
      organization: { id: 3, name: 'Green Tunisia' },
    },
    {
      id: 4,
      title: 'Angular Workshop',
      description: 'Build your first Angular app in one afternoon.',
      category: 'WORKSHOP',
      imageUrl: 'https://picsum.photos/seed/workshop/600/300',
      price: 25,
      location: 'ENIT, Tunis',
      applicationDeadline: '2026-11-20T23:59:00',
      startDate: '2026-11-28T14:00:00',
      createdAt: '2026-11-01T11:00:00',
      organization: { id: 1, name: 'GDSC FST' },
    },
  ]);

  readonly events = this._events.asReadonly(); //Version of _events that can't be modified with update() and set()
  readonly categories = computed( () =>
  [...new Set(this._events().map((e)=>e.category))].sort() );


  getAll(): Observable<EventItem[]>{
    return of(this._events());
  }

  getById(id: number): Observable<EventItem |undefined>{
    return of(this._events().find( (e)=>e.id===id ));
  }
  create(request: EventRequest): Observable<EventItem>{
    const newEvent: EventItem = {
      ...request,
      category: request.category.trim().toUpperCase(),
      id: Math.max(0, ...this._events().map( (e)=>e.id ))+1,
      organization: this.currentOrganization,
      createdAt: '11-24-2026',
    };
    this._events.update((list)=>[newEvent, ...list]);
    return of(newEvent);
  }

  update(id: number, request: EventRequest): Observable<EventItem | undefined> {
    let updated: EventItem | undefined;
    this._events.update((list) =>
      list.map((e) => {
        if (e.id !== id) return e;
        updated = {
          ...e,
          ...request,
          category: request.category.trim().toUpperCase(),
        };
        return updated;
      })
    );
    return of(updated);
  }

  delete(id: number): Observable<void>{
    this._events.update( (list) => list.filter( (e) =>e.id !==id ) );
    return of (undefined); //Indicate that the operation has completed
  }

}
