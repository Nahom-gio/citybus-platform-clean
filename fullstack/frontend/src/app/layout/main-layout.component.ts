import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-main-layout',
  template: `
    <div class="app-shell">
      <header class="topbar">
        <div class="brand">City Bus Platform</div>
        <nav class="topnav">
          <button mat-button routerLink="/passenger" routerLinkActive="active-link">Passenger</button>
          <button mat-button routerLink="/dispatcher" routerLinkActive="active-link">Dispatcher</button>
          <button mat-button routerLink="/admin" routerLinkActive="active-link" *ngIf="auth.hasRole('ADMIN')">Admin</button>
          <button mat-stroked-button color="primary" (click)="logout()">Logout</button>
        </nav>
      </header>
      <main class="main-content">
        <router-outlet></router-outlet>
      </main>
    </div>
  `,
  styles: [`
    .topbar {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px 28px;
      background: #0f172a;
      color: #f8fafc;
      position: sticky;
      top: 0;
      z-index: 100;
    }
    .brand {
      font-weight: 600;
      letter-spacing: .02em;
    }
    .topnav {
      display: flex;
      gap: 8px;
      align-items: center;
    }
    .topnav button {
      color: #e2e8f0;
    }
    .topnav button.active-link {
      background: rgba(255,255,255,0.18);
    }
    .topnav .mat-mdc-stroked-button .mdc-button__label {
      color: #1d4ed8;
    }
    .main-content {
      min-height: calc(100vh - 56px);
    }
  `]
})
export class MainLayoutComponent {
  constructor(public auth: AuthService, private router: Router) {}

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
