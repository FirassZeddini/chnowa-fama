import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { OrganizationDirectoryItem } from '../models/organization';
import { OrganizationService } from './organization';

describe('OrganizationService', () => {
  let service: OrganizationService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OrganizationService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('loads the public approved-organization directory', () => {
    const organizations: OrganizationDirectoryItem[] = [
      {
        id: 3,
        name: 'Securinets INSAT',
        description: 'Student cybersecurity club.',
      },
    ];
    let response: OrganizationDirectoryItem[] | undefined;

    service.getApprovedOrganizations().subscribe((result) => (response = result));

    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizations`,
    );
    expect(request.request.method).toBe('GET');
    request.flush(organizations);
    expect(response).toEqual(organizations);
  });
});
