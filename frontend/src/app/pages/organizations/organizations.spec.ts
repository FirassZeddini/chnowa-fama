import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { OrganizationDirectoryItem } from '../../models/organization';
import { Organizations } from './organizations';

describe('Organizations', () => {
  let fixture: ComponentFixture<Organizations>;
  let component: Organizations;
  let httpTestingController: HttpTestingController;

  const directory: OrganizationDirectoryItem[] = [
    {
      id: 3,
      name: 'Securinets INSAT',
      description: 'Student cybersecurity club.',
    },
    {
      id: 4,
      name: 'Design Club ENIT',
      description: 'A community for student designers.',
    },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Organizations],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Organizations);
    component = fixture.componentInstance;
    httpTestingController = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('loads approved organizations and filters the directory by search text', () => {
    const request = httpTestingController.expectOne(
      `${environment.apiBaseUrl}/api/organizations`,
    );
    expect(request.request.method).toBe('GET');
    request.flush(directory);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Securinets INSAT');
    expect(fixture.nativeElement.textContent).toContain('Design Club ENIT');

    const searchInput = fixture.nativeElement.querySelector(
      'input[type="search"]',
    ) as HTMLInputElement;
    searchInput.value = 'cybersecurity';
    searchInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Securinets INSAT');
    expect(fixture.nativeElement.textContent).not.toContain('Design Club ENIT');
  });

  it('shows a clear error if the organization directory cannot be loaded', () => {
    httpTestingController
      .expectOne(`${environment.apiBaseUrl}/api/organizations`)
      .flush(
        { message: 'Please try again later' },
        { status: 500, statusText: 'Server Error' },
      );
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]')?.textContent)
      .toContain('Please try again later');
  });
});
