import type { Routes } from '@angular/router';

import { authGuard } from './auth/auth.guard';
import { AuthPage } from './auth/auth-page';
import { HomePage } from './home/home-page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: 'login', component: AuthPage },
  { path: 'register', component: AuthPage, data: { mode: 'register' } },
  { path: 'home', component: HomePage, canActivate: [authGuard] },
  { path: '**', redirectTo: 'home' },
];
