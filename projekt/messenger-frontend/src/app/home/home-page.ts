import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from '../auth/auth.service';

@Component({
  template: `
    <main class="panel">
      <h1>Strona główna</h1>
      <button type="button" (click)="logout()" [disabled]="busy()">
        {{ busy() ? 'Wylogowywanie…' : 'Wyloguj' }}
      </button>

      @if (errorMessage()) {
        <p class="error" role="alert">{{ errorMessage() }}</p>
      }
    </main>
  `,
})
export class HomePage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly busy = signal(false);
  protected readonly errorMessage = signal('');

  protected async logout(): Promise<void> {
    if (this.busy()) {
      return;
    }

    this.errorMessage.set('');
    this.busy.set(true);
    try {
      await this.auth.logout();
      await this.router.navigateByUrl('/login', { replaceUrl: true });
    } catch {
      this.errorMessage.set('Nie udało się wylogować. Spróbuj ponownie.');
    } finally {
      this.busy.set(false);
    }
  }
}
