import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { AuthGuard } from './core/guards/auth.guard';
import { LoginComponent } from './core/auth/login-signup/login/login.component';
import { RegisterComponent } from './core/auth/login-signup/register/register.component';

const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },

  // Landing page (lazy-loaded)
  { path: 'home', loadChildren: () => import('./core/pages/landing/landing.module').then(m => m.LandingModule) },

  // Auth pages
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // Dashboard (protected)
  { path: 'dashboard', canActivate: [AuthGuard], loadChildren: () => import('./core/pages/dashboard/dashboard.module').then(m => m.DashboardModule) },

  // Wildcard LAST
  { path: '**', redirectTo: 'home' }

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
