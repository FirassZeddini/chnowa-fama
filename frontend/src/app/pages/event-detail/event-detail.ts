import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, distinctUntilChanged, finalize, map, of, switchMap } from 'rxjs';
import { EventItem } from '../../models/event';
import { EventDeadlineStatusPipe } from '../../pipes/event-deadline-status.pipe';
import { ApplicationService } from '../../services/application';
import { getApiErrorMessage } from '../../services/api-error-message';
import { AuthService } from '../../services/auth';
import { EventService } from '../../services/event';

type EventDetailState =
  | { kind: 'loading' }
  | { kind: 'loaded'; event: EventItem }
  | { kind: 'not-found' }
  | { kind: 'error'; message: string };

@Component({
  selector: 'app-event-detail',
  imports: [DatePipe, EventDeadlineStatusPipe, RouterLink],
  templateUrl: './event-detail.html',
  styleUrl: './event-detail.scss',
})
export class EventDetail {
  private readonly route = inject(ActivatedRoute);
  private readonly eventService = inject(EventService);
  private readonly applicationService = inject(ApplicationService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly authService = inject(AuthService);

  readonly state = signal<EventDetailState>({ kind: 'loading' });
  readonly isStudent = computed(() => this.authService.user()?.role === 'STUDENT');
  readonly isSignedIn = this.authService.isSignedIn;
  readonly isSubmittingApplication = signal(false);
  readonly applicationError = signal<string | null>(null);
  readonly applicationSubmitted = signal(false);
  readonly canEditEvent = computed(() => {
    const currentUser = this.authService.user();
    const detailState = this.state();
    return (
      detailState.kind === 'loaded' &&
      currentUser?.role === 'ORGANIZER' &&
      currentUser.organization?.approvalStatus === 'APPROVED' &&
      currentUser.organization.id === detailState.event.organization.id
    );
  });

  constructor() {
    this.route.paramMap
      .pipe(
        map((params) => Number(params.get('id'))),
        distinctUntilChanged(),
        switchMap((id) => {
          if (!Number.isSafeInteger(id) || id < 1) {
            return of({ kind: 'not-found' } as const);
          }

          this.state.set({ kind: 'loading' });
          this.applicationError.set(null);
          this.applicationSubmitted.set(false);
          return this.eventService.getById(id).pipe(
            map((event) => ({ kind: 'loaded', event }) as const),
            catchError((error: unknown) => {
              if (error instanceof HttpErrorResponse && error.status === 404) {
                return of({ kind: 'not-found' } as const);
              }
              return of({
                kind: 'error',
                message: 'Could not load this event. Check your connection and try again.',
              } as const);
            }),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((state) => this.state.set(state));
  }

  applyToEvent(): void {
    const detailState = this.state();
    if (
      detailState.kind !== 'loaded' ||
      !this.isStudent() ||
      this.isSubmittingApplication()
    ) {
      return;
    }

    this.applicationError.set(null);
    this.applicationSubmitted.set(false);
    this.isSubmittingApplication.set(true);

    this.applicationService
      .applyToEvent(detailState.event.id)
      .pipe(finalize(() => this.isSubmittingApplication.set(false)))
      .subscribe({
        next: () => this.applicationSubmitted.set(true),
        error: (error: unknown) =>
          this.applicationError.set(
            getApiErrorMessage(
              error,
              'Could not submit your application. Please try again.',
            ),
          ),
      });
  }
}
