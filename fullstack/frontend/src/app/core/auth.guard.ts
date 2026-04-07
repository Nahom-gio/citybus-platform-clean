import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    const token = this.auth.getToken();
    if (!token) {
      this.router.navigate(['/login']);
      return false;
    }
    const roles = route.data['roles'] as string[] | undefined;
    const profile = this.auth.profileSnapshot;
    if (roles && profile && !roles.some(role => profile.roles.includes(role))) {
      this.router.navigate(['/passenger']);
      return false;
    }
    return true;
  }
}
