import { Routes } from '@angular/router';
import { authGuard, publicGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [publicGuard],
    loadComponent: () => import('./features/login/login.page').then((m) => m.LoginPage),
  },
  {
    path: 'prestamos',
    canActivate: [authGuard],
    loadComponent: () => import('./features/prestamos/prestamos.page').then((m) => m.PrestamosPage),
  },
  { path: '', redirectTo: 'prestamos', pathMatch: 'full' },
  { path: '**', redirectTo: 'prestamos' },
];
