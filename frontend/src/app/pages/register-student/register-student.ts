import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { StudentRegistrationRequest } from '../../models/auth';
import { AuthService } from '../../services/auth';
import { parseRegistrationError } from '../registration/registration-error';
import { passwordConfirmationValidator } from '../registration/password-confirmation.validator';

@Component({
  selector: 'app-register-student',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register-student.html',
  styleUrl: '../registration-form.scss',
})
export class RegisterStudent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  readonly form = this.formBuilder.nonNullable.group(
    {
      fullName: [
        '',
        [
          Validators.required,
          Validators.pattern(/\S/),
          Validators.minLength(2),
          Validators.maxLength(120),
        ],
      ],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(190)]],
      password: [
        '',
        [Validators.required, Validators.minLength(8), Validators.maxLength(100)],
      ],
      confirmPassword: ['', Validators.required],
    },
    { validators: passwordConfirmationValidator },
  );
  readonly isSubmitting = signal(false);
  readonly registrationComplete = signal(false);
  readonly serverMessage = signal<string | null>(null);
  readonly serverFieldErrors = signal<Record<string, string>>({});

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.isSubmitting.set(true);
    this.registrationComplete.set(false);
    this.serverMessage.set(null);
    this.serverFieldErrors.set({});

    const values = this.form.getRawValue();
    const request: StudentRegistrationRequest = {
      fullName: values.fullName.trim(),
      email: values.email.trim(),
      password: values.password,
    };

    this.authService
      .registerStudent(request)
      .pipe(finalize(() => this.isSubmitting.set(false)))
      .subscribe({
        next: () => {
          this.registrationComplete.set(true);
          this.form.reset();
          void this.router.navigateByUrl('/');
        },
        error: (error: unknown) => {
          const registrationError = parseRegistrationError(error);
          this.serverMessage.set(registrationError.message);
          this.serverFieldErrors.set(registrationError.fieldErrors);
        },
      });
  }
}
