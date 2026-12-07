import { Routes } from '@angular/router';
import { LoginComponent } from './ferme/login/login.component';
import { RegisterComponent } from './ferme/register/register.component';
import { DashboardComponent } from './ferme/dashboard/dashboard.component';
import { authGuard } from './core/Guard/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: 'dashboard' }
];