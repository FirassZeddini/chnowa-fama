import { HttpErrorResponse } from '@angular/common/http';

export interface RegistrationError {
  message: string;
  fieldErrors: Record<string, string>;
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

export function parseRegistrationError(error: unknown): RegistrationError {
  const fallbackMessage = 'Could not create your account. Please try again.';
  if (!(error instanceof HttpErrorResponse) || !isRecord(error.error)) {
    return { message: fallbackMessage, fieldErrors: {} };
  }

  const message =
    typeof error.error['message'] === 'string'
      ? error.error['message']
      : fallbackMessage;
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
