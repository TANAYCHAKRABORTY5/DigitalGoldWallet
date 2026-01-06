import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot, Router, UrlTree } from '@angular/router';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/login-signup/auth.service';

@Injectable({
  providedIn: 'root'
})
export class AdminGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): boolean | UrlTree | Observable<boolean | UrlTree> | Promise<boolean | UrlTree> {
    const token = this.authService.getToken();

    if (!token) {
      // Not authenticated -> redirect to login
      return this.router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    }

    if (this.authService.isAdmin()) {
      return true;
    }

    // Not admin -> redirect to dashboard home with error message
    console.warn('Access denied: Admin role required');
    return this.router.createUrlTree(['/dashboard']);
  }
}

