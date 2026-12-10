import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const eventDateRangeValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const deadline = control.get('applicationDeadline')?.value;
  const startDate = control.get('startDate')?.value;
  const endDate = control.get('endDate')?.value;
  const errors: ValidationErrors = {};

  if (
    typeof deadline === 'string' &&
    typeof startDate === 'string' &&
    deadline &&
    startDate &&
    deadline > startDate
  ) {
    errors['deadlineAfterStart'] = true;
  }

  if (
    typeof startDate === 'string' &&
    typeof endDate === 'string' &&
    startDate &&
    endDate &&
    endDate < startDate
  ) {
    errors['endBeforeStart'] = true;
  }

  return Object.keys(errors).length > 0 ? errors : null;
};
