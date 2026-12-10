import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { OrganizationDirectoryItem } from '../models/organization';

@Injectable({
  providedIn: 'root',
})
export class OrganizationService {
  private readonly http = inject(HttpClient);

  getApprovedOrganizations(): Observable<OrganizationDirectoryItem[]> {
    return this.http.get<OrganizationDirectoryItem[]>(
      `${environment.apiBaseUrl}/api/organizations`,
    );
  }
}
