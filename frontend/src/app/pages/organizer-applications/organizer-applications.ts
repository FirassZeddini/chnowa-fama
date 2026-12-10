import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import {
  ApplicationDecision,
  OrganizerApplication,
} from '../../models/application';
import { ApplicationService } from '../../services/application';
import { getApiErrorMessage } from '../../services/api-error-message';

@Component({
  selector: 'app-organizer-applications',
  imports: [DatePipe, RouterLink],
  templateUrl: './organizer-applications.html',
  styleUrl: './organizer-applications.scss',
})
export class OrganizerApplications implements OnInit {
  private readonly applicationService = inject(ApplicationService);
  private readonly destroyRef = inject(DestroyRef);

  readonly applications = signal<OrganizerApplication[]>([]);
  readonly isLoading = signal(true);
  readonly reviewingApplicationId = signal<number | null>(null);
  readonly reviewingDecision = signal<ApplicationDecision | null>(null);
  readonly pageError = signal<string | null>(null);
  readonly reviewErrors = signal<Record<number, string>>({});
  readonly reviewedApplicationId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadApplications();
  }

  loadApplications(): void {
    this.isLoading.set(true);
    this.pageError.set(null);
    this.applicationService
      .getForOrganizer()
      .pipe(
        finalize(() => this.isLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (applications) => this.applications.set(applications),
        error: (error: unknown) =>
          this.pageError.set(
            getApiErrorMessage(
              error,
              'Could not load applications. Please try again.',
            ),
          ),
      });
  }

  review(
    application: OrganizerApplication,
    decision: ApplicationDecision,
  ): void {
    if (
      application.status !== 'PENDING' ||
      this.reviewingApplicationId() !== null
    ) {
      return;
    }

    this.reviewingApplicationId.set(application.id);
    this.reviewingDecision.set(decision);
    this.reviewedApplicationId.set(null);
    const errors = { ...this.reviewErrors() };
    delete errors[application.id];
    this.reviewErrors.set(errors);

    this.applicationService
      .decide(application.id, decision)
      .pipe(
        finalize(() => {
          this.reviewingApplicationId.set(null);
          this.reviewingDecision.set(null);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (updatedApplication) => {
          this.applications.update((applications) =>
            applications.map((current) =>
              current.id === updatedApplication.id
                ? updatedApplication
                : current,
            ),
          );
          this.reviewedApplicationId.set(updatedApplication.id);
        },
        error: (error: unknown) => {
          this.reviewErrors.update((currentErrors) => ({
            ...currentErrors,
            [application.id]: getApiErrorMessage(
              error,
              'Could not review this application. Please try again.',
            ),
          }));
        },
      });
  }
}
