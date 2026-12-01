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
      title: 'Build for Tunisia 2026',
      description: '48 hours. Bold ideas. Build tech that makes a real difference with your next team.',
      category: 'HACKATHON',
      imageUrl: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&w=800&q=80',
      price: 0,
      location: 'INSAT, Tunis',
      applicationDeadline: '2026-12-10T23:59:00',
      startDate: '2026-12-12T09:00:00',
      endDate: '2026-12-13T09:00:00',
      createdAt: '2026-11-20T10:00:00',
      organization: { id: 1, name: 'IEEE INSAT Student Branch' },
    },
    {
      id: 2,
      title: 'Capture the Flag: CyberQuest',
      description: 'Think like a hacker. Solve challenges in web security, crypto, and forensics.',
      category: 'CTF',
      imageUrl: 'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=800&q=80',
      price: 0,
      location: 'INSAT, Tunis',
      applicationDeadline: '2026-12-16T18:00:00',
      startDate: '2026-12-19T14:00:00',
      createdAt: '2026-11-18T09:30:00',
      organization: { id: 2, name: 'Securinets INSAT' },
    },
    {
      id: 3,
      title: 'A cleaner coast, together',
      description: 'Give a morning to the Mediterranean. Join our community beach cleanup.',
      category: 'VOLUNTEERING',
      imageUrl: 'https://images.unsplash.com/photo-1500375592092-40eb2168fd21?auto=format&fit=crop&w=800&q=80',
      price: 0,
      location: 'La Marsa',
      applicationDeadline: '2026-12-04T12:00:00',
      startDate: '2026-12-06T08:00:00',
      createdAt: '2026-11-15T16:45:00',
      organization: { id: 3, name: 'Tunisia Recyclage' },
    },
    {
      id: 4,
      title: 'Design the Future: UI/UX Jam',
      description: 'Create thoughtful digital experiences with designers from across Tunisia.',
      category: 'DESIGN',
      imageUrl: 'https://images.unsplash.com/photo-1524758631624-e2822e304c36?auto=format&fit=crop&w=800&q=80',
      price: 25,
      location: 'ENIT, Tunis',
      applicationDeadline: '2026-12-15T23:59:00',
      startDate: '2026-12-18T14:00:00',
      createdAt: '2026-11-22T11:00:00',
      organization: { id: 4, name: 'Design Club ENIT' },
    },
    {
      id: 5,
      title: 'AI for Good: Student Challenge',
      description: 'Team up to turn practical AI ideas into projects that help your community.',
      category: 'CHALLENGE',
      imageUrl: 'https://images.unsplash.com/photo-1531482615713-2afd69097998?auto=format&fit=crop&w=800&q=80',
      price: 0,
      location: 'Technopark El Ghazala',
      applicationDeadline: '2026-12-18T23:59:00',
      startDate: '2026-12-22T09:00:00',
      createdAt: '2026-11-24T11:00:00',
      organization: { id: 5, name: 'AI Society Tunisia' },
    },
    {
      id: 6,
      title: 'Career Launch: CV & Interview Lab',
      description: 'Get practical feedback on your CV and practice interviews with mentors.',
      category: 'WORKSHOP',
      imageUrl: 'https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=800&q=80',
      price: 15,
      location: 'Campus Manar, Tunis',
      applicationDeadline: '2026-12-21T18:00:00',
      startDate: '2026-12-26T10:00:00',
      createdAt: '2026-11-25T11:00:00',
      organization: { id: 6, name: 'Tunisian Student Network' },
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
