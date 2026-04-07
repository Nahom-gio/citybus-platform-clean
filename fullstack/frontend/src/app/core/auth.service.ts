import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface SessionUser {
  username: string;
  roles: string[];
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly tokenKey = 'citybus_token';
  private readonly profile$ = new BehaviorSubject<SessionUser | null>(null);

  constructor(private http: HttpClient) {
    const token = this.getToken();
    if (token) {
      this.fetchProfile().subscribe();
    }
  }

  login(username: string, password: string) {
    return this.http.post<{ token: string }>(`${environment.apiUrl}/api/auth/login`, { username, password })
      .pipe(tap(res => {
        localStorage.setItem(this.tokenKey, res.token);
        this.fetchProfile().subscribe();
      }));
  }

  fetchProfile() {
    return this.http.get<{ username: string, roles: string[] }>(`${environment.apiUrl}/api/auth/me`)
      .pipe(tap(profile => this.profile$.next({ username: profile.username, roles: profile.roles })));
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    this.profile$.next(null);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  hasRole(role: string): boolean {
    return this.profile$.value?.roles.includes(role) ?? false;
  }

  observeProfile() {
    return this.profile$.asObservable();
  }

  get profileSnapshot(): SessionUser | null {
    return this.profile$.value;
  }
}
