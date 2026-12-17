import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { AuthService } from './auth.service';
import { Credentials } from './auth.types';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './auth-page.html',
})
export class AuthPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly formBuilder = inject(FormBuilder).nonNullable;

  protected readonly isRegistration = this.route.snapshot.data['mode'] === 'register';
  protected readonly queryParams = toSignal(this.route.queryParamMap, {
    initialValue: this.route.snapshot.queryParamMap,
  });

  protected readonly busy = signal(false);
  protected readonly errorMessage = signal('');

  protected readonly form = this.formBuilder.group({
    username: [
      '',
      this.isRegistration
        ? [Validators.required, Validators.pattern(/^[a-zA-Z0-9_]{3,32}$/)]
        : [Validators.required],
    ],
    password: [
      '',
      this.isRegistration
        ? [Validators.required, Validators.minLength(12), Validators.maxLength(256)]
        : [Validators.required],
    ],
    passwordConfirm: [
      '',
      this.isRegistration
        ? [Validators.required, Validators.minLength(12), Validators.maxLength(256)]
        : [],
    ],
  });

  constructor() {
    if (this.isRegistration) {
      this.form.addValidators(passwordMatchValidator);
    }
  }

  protected async submit(): Promise<void> {
    if (this.busy()) {
      return;
    }

    this.errorMessage.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.busy.set(true);
    try {
      const { username, password } = this.form.getRawValue();
      const credentials: Credentials = { username, password };

      if (this.isRegistration) {
        await this.auth.register(credentials);
      } else {
        await this.auth.login(credentials);
      }
      await this.router.navigateByUrl('/home', { replaceUrl: true });
    } catch (error) {
      this.errorMessage.set(this.describeError(error));
    } finally {
      this.busy.set(false);
    }
  }

  private describeError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      switch (error.status) {
        case 401:
          return 'Nieprawidłowa nazwa użytkownika lub hasło.';
        case 409:
          return 'Ta nazwa użytkownika jest już zajęta.';
        case 400:
          return 'Serwer odrzucił dane. Sprawdź nazwę użytkownika i hasło.';
        case 0:
        case 502:
        case 503:
        case 504:
          return 'Brak połączenia z serwerem. Spróbuj ponownie.';
      }
    }

    return 'Nie udało się wysłać formularza. Spróbuj ponownie.';
  }
}

export const passwordMatchValidator: ValidatorFn = (group: AbstractControl) => {
  const password = group.get('password')?.value;
  const passwordConfirm = group.get('passwordConfirm')?.value;
  return password === passwordConfirm ? null : { passwordMismatch: true };
};
