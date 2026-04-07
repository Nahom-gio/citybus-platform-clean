import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { finalize } from 'rxjs/operators';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="login-shell">
      <mat-card class="login-panel">
        <div class="login-hero">
          <div class="login-logo"><!-- placeholder for logo --></div>
          <div>
            <h2>City Bus Control Room</h2>
            <p>Use your dispatcher, admin, or passenger credentials.</p>
          </div>
        </div>
        <form [formGroup]="form" (ngSubmit)="submit()" class="login-form">
          <mat-form-field appearance="fill" floatLabel="always" class="login-field">
            <mat-label>Username</mat-label>
            <input matInput formControlName="username" autocomplete="username">
            <mat-error *ngIf="form.controls['username'].hasError('required')">Username is required</mat-error>
          </mat-form-field>
          <mat-form-field appearance="fill" floatLabel="always" class="login-field">
            <mat-label>Password</mat-label>
            <input matInput type="password" formControlName="password" autocomplete="current-password">
            <mat-error *ngIf="form.controls['password'].hasError('required')">Password is required</mat-error>
          </mat-form-field>
          <div class="error-banner" *ngIf="authError">
            {{ authError }}
          </div>
          <button mat-raised-button color="primary" type="submit" class="cta" [disabled]="form.invalid || loading">
            {{ loading ? 'Signing in...' : 'Access Console' }}
          </button>
          <button mat-button type="button" class="link-btn">Forgot Password?</button>
        </form>
        <mat-progress-bar *ngIf="loading" mode="indeterminate"></mat-progress-bar>
        <div class="seed-note">Seeded accounts: passenger1 / dispatcher1 / admin1 with Password123!</div>
      </mat-card>
    </div>
  `,
  styles: [`
    .login-shell {
      min-height: 100vh;
      display: flex;
      justify-content: center;
      align-items: center;
      background: linear-gradient(135deg, #b0c4ff, #e6f0ff 60%, #fdf7ff);
      padding: 24px;
    }
    .login-panel {
      width: 420px;
      border-radius: 28px;
      padding: 32px;
      box-shadow: 0 25px 60px rgba(15,23,42,0.18);
    }
    .login-hero {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 20px;
    }
    .login-logo {
      width: 56px;
      height: 56px;
      border-radius: 18px;
      background: linear-gradient(135deg, #3b82f6, #2563eb);
    }
    .login-hero h2 {
      margin: 0;
      font-size: 1.4rem;
      color: #0f172a;
    }
    .login-hero p {
      margin: 2px 0 0;
      color: #64748b;
      font-size: 0.9rem;
    }
    .login-form {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .login-field {
      width: 100%;
    }
    .cta {
      height: 48px;
      border-radius: 999px;
      font-weight: 600;
    }
    .link-btn {
      font-size: 0.85rem;
      color: #475569;
      align-self: center;
    }
    .error-banner {
      background: #fee2e2;
      color: #991b1b;
      padding: 8px 12px;
      border-radius: 6px;
      font-size: 0.85rem;
    }
    .seed-note {
      margin-top: 12px;
      text-align: center;
      font-size: 0.85rem;
      color: #475569;
    }
  `]
})
export class LoginComponent {
  form: FormGroup;
  loading = false;
  authError = '';

  constructor(private fb: FormBuilder, private auth: AuthService, private router: Router, private snack: MatSnackBar) {
    this.form = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  submit() {
    if (this.form.invalid || this.loading) { return; }
    const { username, password } = this.form.value;
    this.loading = true;
    this.authError = '';
    this.auth.login(username!, password!).pipe(
      finalize(() => this.loading = false)
    ).subscribe({
      next: () => {
        this.snack.open('Welcome back', 'dismiss', { duration: 2000 });
        this.router.navigate(['/passenger']);
      },
      error: () => {
        this.authError = 'Unable to verify credentials. Please check the username/password pair.';
        this.snack.open('Login failed', 'dismiss', { duration: 3000 });
      }
    });
  }
}
