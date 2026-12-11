import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ApplicationDecision,
  EventApplication,
  OrganizerApplication,
} from '../models/application';

@Injectable({
  providedIn: 'root',
})
export class ApplicationService {
  private readonly http = inject(HttpClient);

  applyToEvent(eventId: number): Observable<EventApplication> {
    return this.http.post<EventApplication>(
      `${environment.apiBaseUrl}/api/events/${eventId}/applications`,
      null,
    );
  }

  getMine(): Observable<EventApplication[]> {
    return this.http.get<EventApplication[]>(
      `${environment.apiBaseUrl}/api/applications/me`,
    );
  }

  withdraw(applicationId: number): Observable<EventApplication> {
    return this.http.patch<EventApplication>(
      `${environment.apiBaseUrl}/api/applications/${applicationId}/withdraw`,
      null,
    );
  }

  removeWithdrawn(applicationId: number): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiBaseUrl}/api/applications/${applicationId}`,
    );
  }

  getForOrganizer(): Observable<OrganizerApplication[]> {
    return this.http.get<OrganizerApplication[]>(
      `${environment.apiBaseUrl}/api/organizer/applications`,
    );
  }

  decide(
    applicationId: number,
    decision: ApplicationDecision,
  ): Observable<OrganizerApplication> {
    return this.http.patch<OrganizerApplication>(
      `${environment.apiBaseUrl}/api/organizer/applications/${applicationId}/decision`,
      { decision },
    );
  }
}
