import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { EventApplication } from '../../models/application';
import { ApplicationService } from '../../services/application';
import { getApiErrorMessage } from '../../services/api-error-message';

@Component({
  selector: 'app-my-applications',
  imports: [DatePipe, RouterLink],
  templateUrl: './my-applications.html',
  styleUrl: './my-applications.scss',
})
export class MyApplications implements OnInit {
  private readonly applicationService = inject(ApplicationService);
  private readonly destroyRef = inject(DestroyRef);

  readonly applications = signal<EventApplication[]>([]);
  readonly isLoading = signal(true);
  readonly isWithdrawingId = signal<number | null>(null);
  readonly isDeletingId = signal<number | null>(null);
  readonly pageError = signal<string | null>(null);
  readonly withdrawalErrors = signal<Record<number, string>>({});
  readonly deletionErrors = signal<Record<number, string>>({});
  readonly deletionNotice = signal<string | null>(null);
  readonly withdrawnApplicationId = signal<number | null>(null);

  ngOnInit(): void {
    this.loadApplications();
  }

  loadApplications(): void {
    this.isLoading.set(true);
    this.pageError.set(null);
    this.applicationService
      .getMine()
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
              'Could not load your applications. Please try again.',
            ),
          ),
      });
  }

  withdraw(application: EventApplication): void {
    if (
      application.status !== 'PENDING' ||
      this.isWithdrawingId() !== null ||
      this.isDeletingId() !== null
    ) {
      return;
    }

    this.isWithdrawingId.set(application.id);
    this.withdrawnApplicationId.set(null);
    const errors = { ...this.withdrawalErrors() };
    delete errors[application.id];
    this.withdrawalErrors.set(errors);

    this.applicationService
      .withdraw(application.id)
      .pipe(
        finalize(() => this.isWithdrawingId.set(null)),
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
          this.withdrawnApplicationId.set(updatedApplication.id);
        },
        error: (error: unknown) => {
          this.withdrawalErrors.update((currentErrors) => ({
            ...currentErrors,
            [application.id]: getApiErrorMessage(
              error,
              'Could not withdraw this application. Please try again.',
            ),
          }));
        },
      });
  }

  removeWithdrawn(application: EventApplication): void {
    if (
      application.status !== 'WITHDRAWN' ||
      this.isDeletingId() !== null ||
      this.isWithdrawingId() !== null
    ) {
      return;
    }

    this.isDeletingId.set(application.id);
    this.deletionNotice.set(null);
    const errors = { ...this.deletionErrors() };
    delete errors[application.id];
    this.deletionErrors.set(errors);

    this.applicationService
      .removeWithdrawn(application.id)
      .pipe(
        finalize(() => this.isDeletingId.set(null)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.applications.update((applications) =>
            applications.filter((current) => current.id !== application.id),
          );
          this.deletionNotice.set('Withdrawn application removed.');
        },
        error: (error: unknown) => {
          this.deletionErrors.update((currentErrors) => ({
            ...currentErrors,
            [application.id]: getApiErrorMessage(
              error,
              'Could not remove this withdrawn application. Please try again.',
            ),
          }));
        },
      });
  }
}
