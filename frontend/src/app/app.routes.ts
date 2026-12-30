import { Routes } from '@angular/router';
import { requireGuest, requireSession } from './auth/auth.guards';
import { Login } from './auth/login';
import { Home } from './home/home';

export const routes: Routes = [
  { path: '', component: Home, pathMatch: 'full', canActivate: [requireSession], title: 'Tadbir' },
  { path: 'login', component: Login, canActivate: [requireGuest], title: 'Connexion — Tadbir' },
  { path: '**', redirectTo: '' },
];
