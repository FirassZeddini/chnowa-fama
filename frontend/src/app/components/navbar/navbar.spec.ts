import { Component, WritableSignal, computed, signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { SignedInUser } from '../../models/auth';
import { AuthService } from '../../services/auth';
import { Navbar } from './navbar';

@Component({ template: '' })
class EmptyPage {}

describe('Navbar', () => {
  let fixture: ComponentFixture<Navbar>;
  let userState: WritableSignal<SignedInUser | null>;

  const student: SignedInUser = {
    id: 5,
    fullName: 'Test Student',
    email: 'student@example.com',
    role: 'STUDENT',
    createdAt: '2026-12-10T12:00:00Z',
    organization: null,
  };
  const approvedOrganizer: SignedInUser = {
    ...student,
    id: 8,
    fullName: 'Test Organizer',
    email: 'organizer@example.com',
    role: 'ORGANIZER',
    organization: {
      id: 3,
      name: 'Test Organization',
      description: 'Organization for navigation tests',
      approvalStatus: 'APPROVED',
    },
  };

  async function createComponent(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [Navbar],
      providers: [
        provideRouter([
          { path: 'student/applications', component: EmptyPage },
          { path: 'organizations', component: EmptyPage },
          { path: '', component: EmptyPage },
        ]),
        {
          provide: AuthService,
          useValue: {
            user: userState.asReadonly(),
            isSignedIn: computed(() => userState() !== null),
            restoreSession: () => of(userState()),
            logout: () => userState.set(null),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Navbar);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  }

  beforeEach(() => {
    userState = signal<SignedInUser | null>(student);
  });

  it('shows logout to signed-in users and returns them to events after clicking it', async () => {
    await createComponent();
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/student/applications');
    fixture.detectChanges();

    const logoutButton = fixture.nativeElement.querySelector(
      'button.logout-button',
    ) as HTMLButtonElement;
    expect(logoutButton).not.toBeNull();
    logoutButton.click();
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(userState()).toBeNull();
    expect(router.url).toBe('/');
    expect(fixture.nativeElement.querySelector('button.logout-button')).toBeNull();
    expect(fixture.nativeElement.querySelector('.login-link')).not.toBeNull();
  });

  it('does not show logout to signed-out users', async () => {
    userState.set(null);
    await createComponent();

    expect(fixture.nativeElement.querySelector('button.logout-button')).toBeNull();
    expect(fixture.nativeElement.querySelector('.login-link')).not.toBeNull();
  });

  it('opens the organizations directory from the navigation link', async () => {
    await createComponent();
    const router = TestBed.inject(Router);

    const organizationsLink = fixture.nativeElement.querySelector(
      'a[routerLink="/organizations"]',
    ) as HTMLAnchorElement;
    organizationsLink.click();
    await fixture.whenStable();

    expect(router.url).toBe('/organizations');
  });

  it('shows the application review link only to approved organizers', async () => {
    userState.set(approvedOrganizer);
    await createComponent();

    expect(
      fixture.nativeElement.querySelector(
        'a[routerLink="/organizer/applications"]',
      ),
    ).not.toBeNull();

    userState.set({
      ...approvedOrganizer,
      organization: {
        ...approvedOrganizer.organization!,
        approvalStatus: 'PENDING',
      },
    });
    fixture.detectChanges();

    expect(
      fixture.nativeElement.querySelector(
        'a[routerLink="/organizer/applications"]',
      ),
    ).toBeNull();
    expect(fixture.nativeElement.textContent).toContain('Approval pending');
  });
});
