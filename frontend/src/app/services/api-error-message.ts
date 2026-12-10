import { HttpErrorResponse } from '@angular/common/http';

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

export function getApiErrorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse) || !isRecord(error.error)) {
    return fallback;
  }

  const message = error.error['message'];
  return typeof message === 'string' && message.trim() ? message : fallback;
}
