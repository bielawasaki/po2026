import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import type { AuthResponse, Credentials, UserResponse } from './auth.types';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenKey = 'messenger.sessionToken';

  login(credentials: Credentials): Promise<void> {
    return this.authenticate('/api/auth/login', credentials);
  }

  register(credentials: Credentials): Promise<void> {
    return this.authenticate('/api/auth/register', credentials);
  }

  async verifySession(): Promise<Boolean> {
    const token = localStorage.getItem(this.tokenKey);
    if (!token) {
      return false;
    }

    try {
      await firstValueFrom(
        this.http.get<UserResponse>('/api/users/me', {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }),
      );
      return true;
    } catch (error) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        await this.removeToken(token);
        return false;
      }
      throw error;
    }
  }

  async logout(): Promise<void> {
    const token = localStorage.getItem(this.tokenKey);
    if (!token) return;

    try {
      await firstValueFrom(
        this.http.post('/api/auth/logout', null, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }),
      );
    } catch (error) {
      if (!(error instanceof HttpErrorResponse && error.status === 401)) {
        throw error;
      }
    }

    await this.removeToken(token);
  }

  private async authenticate(url: string, credentials: Credentials): Promise<void> {
    const response = await firstValueFrom(this.http.post<AuthResponse>(url, credentials));
    localStorage.setItem(this.tokenKey, response.token);
  }

  private async removeToken(token: string): Promise<void> {
    if (localStorage.getItem(this.tokenKey) === token) {
      localStorage.removeItem(this.tokenKey);
    }
  }
}
