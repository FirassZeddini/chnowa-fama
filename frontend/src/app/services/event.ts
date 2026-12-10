import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { EventItem, EventRequest, EventResponse } from '../models/event';

@Injectable({
  providedIn: 'root',
})
export class EventService {
  private readonly http = inject(HttpClient);

  getAll(): Observable<EventItem[]> {
    return this.http.get<EventItem[]>(`${environment.apiBaseUrl}/api/events`);
  }

  getById(id: number): Observable<EventItem> {
    return this.http.get<EventItem>(`${environment.apiBaseUrl}/api/events/${id}`);
  }

  create(request: EventRequest): Observable<EventResponse> {
    return this.http.post<EventResponse>(`${environment.apiBaseUrl}/api/events`, request);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiBaseUrl}/api/events/${id}`);
  }

  update(id: number, request: EventRequest): Observable<EventResponse> {
    return this.http.put<EventResponse>(
      `${environment.apiBaseUrl}/api/events/${id}`,
      request,
    );
  }
}
