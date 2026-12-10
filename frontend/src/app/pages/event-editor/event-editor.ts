import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { EventRequest, EventResponse } from '../../models/event';
import { AuthService } from '../../services/auth';
import { EventService } from '../../services/event';
import { eventDateRangeValidator } from './event-form.validators';

interface EventApiError {
  message: string;
  fieldErrors: Record<string, string>;
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function parseEventApiError(error: unknown, fallback: string): EventApiError {
  if (!(error instanceof HttpErrorResponse) || !isRecord(error.error)) {
    return { message: fallback, fieldErrors: {} };
  }

  const message =
    typeof error.error['message'] === 'string'
      ? error.error['message']
      : fallback;
  const fieldErrors: Record<string, string> = {};
  const responseFieldErrors = error.error['fieldErrors'];

  if (isRecord(responseFieldErrors)) {
    for (const [field, fieldError] of Object.entries(responseFieldErrors)) {
      if (typeof fieldError === 'string') {
        fieldErrors[field] = fieldError;
      }
    }
  }

  return { message, fieldErrors };
}

@Component({
  selector: 'app-event-editor',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './event-editor.html',
  styleUrl: './event-editor.scss',
})
export class EventEditor implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly authService = inject(AuthService);
  private readonly eventService = inject(EventService);

  readonly editId = signal<number | null>(null);
  readonly isLoading = signal(false);
  readonly isSubmitting = signal(false);
  readonly isDeleting = signal(false);
  readonly eventDeleted = signal(false);
  readonly pageError = signal<string | null>(null);
  readonly serverMessage = signal<string | null>(null);
  readonly serverFieldErrors = signal<Record<string, string>>({});
  readonly successMessage = signal<string | null>(null);
  readonly savedEventId = signal<number | null>(null);

  readonly form = this.formBuilder.nonNullable.group(
    {
      title: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(180)]],
      description: [
        '',
        [Validators.required, Validators.pattern(/\S/), Validators.maxLength(3000)],
      ],
      category: [
        '',
        [Validators.required, Validators.pattern(/\S/), Validators.maxLength(60)],
      ],
      imageUrl: ['', [Validators.pattern(/^https?:\/\/\S+$/i), Validators.maxLength(500)]],
      price: [
        0,
        [
          Validators.required,
          Validators.min(0),
          Validators.max(99999999.99),
          Validators.pattern(/^\d{1,8}(?:\.\d{1,2})?$/),
        ],
      ],
      location: [
        '',
        [Validators.required, Validators.pattern(/\S/), Validators.maxLength(180)],
      ],
      applicationDeadline: ['', Validators.required],
      startDate: ['', Validators.required],
      endDate: [''],
    },
    { validators: eventDateRangeValidator },
  );

  ngOnInit(): void {
    const routeId = this.route.snapshot.paramMap.get('id');
    if (routeId === null) {
      return;
    }

    const id = Number(routeId);
    if (!Number.isSafeInteger(id) || id < 1) {
      this.pageError.set('Event not found.');
      return;
    }

    this.editId.set(id);
    this.isLoading.set(true);
    this.eventService
      .getById(id)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (event) => {
          if (event.organization.id !== this.authService.user()?.organization?.id) {
            this.pageError.set('You can only edit events owned by your organization.');
            return;
          }

          this.form.patchValue({
            title: event.title,
            description: event.description,
            category: event.category,
            imageUrl: event.imageUrl ?? '',
            price: event.price,
            location: event.location,
            applicationDeadline: this.toDateTimeInput(event.applicationDeadline),
            startDate: this.toDateTimeInput(event.startDate),
            endDate: this.toDateTimeInput(event.endDate),
          });
        },
        error: (error: unknown) => {
          this.pageError.set(
            parseEventApiError(error, 'Could not load this event. Please try again.')
              .message,
          );
        },
      });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting.set(true);
    this.serverMessage.set(null);
    this.serverFieldErrors.set({});
    this.successMessage.set(null);

    const values = this.form.getRawValue();
    const request: EventRequest = {
      title: values.title.trim(),
      description: values.description.trim(),
      category: values.category.trim(),
      imageUrl: values.imageUrl.trim() || null,
      price: values.price,
      location: values.location.trim(),
      applicationDeadline: values.applicationDeadline,
      startDate: values.startDate,
      endDate: values.endDate || null,
    };

    const editId = this.editId();
    const saveRequest =
      editId !== null
        ? this.eventService.update(editId, request)
        : this.eventService.create(request);

    saveRequest
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: (event: EventResponse) => {
          this.savedEventId.set(event.id);
          this.successMessage.set(
            editId !== null
              ? 'Event updated successfully.'
              : 'Event created successfully.',
          );
          this.form.markAsPristine();
        },
        error: (error: unknown) => {
          const apiError = parseEventApiError(
            error,
            'Could not save this event. Please try again.',
          );
          this.serverMessage.set(apiError.message);
          this.serverFieldErrors.set(apiError.fieldErrors);
        },
      });
  }

  deleteEvent(): void {
    const id = this.editId();
    if (
      id === null ||
      this.isLoading() ||
      this.isSubmitting() ||
      this.isDeleting() ||
      this.pageError() ||
      !window.confirm('Delete this event? This action cannot be undone.')
    ) {
      return;
    }

    this.isDeleting.set(true);
    this.serverMessage.set(null);
    this.successMessage.set(null);

    this.eventService
      .delete(id)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => this.eventDeleted.set(true),
        error: (error: unknown) => {
          this.serverMessage.set(
            parseEventApiError(
              error,
              'Could not delete this event. Please try again.',
            ).message,
          );
        },
      });
  }

  private toDateTimeInput(value: string | null | undefined): string {
    return value ? value.slice(0, 16) : '';
  }
}
