import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { PassengerService } from '../../services/passenger.service';
import { SearchResult } from '../../models/search-result.model';
import { ReminderPreference } from '../../models/reminder-preference.model';
import { Message } from '../../models/message.model';
import { debounceTime, switchMap, tap, finalize } from 'rxjs/operators';
import { Observable, of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-passenger-dashboard',
  template: `
    <mat-sidenav-container class="dashboard-shell">
      <mat-sidenav class="shell-nav" mode="side" opened>
        <h3>Passenger Console</h3>
        <mat-nav-list>
          <a mat-list-item routerLink="/passenger" routerLinkActive="active-link" [routerLinkActiveOptions]="{ exact: true }">
            <mat-icon matListIcon>space_dashboard</mat-icon>
            <span>Overview</span>
          </a>
          <a mat-list-item routerLink="/dispatcher" routerLinkActive="active-link" *ngIf="auth.hasRole('DISPATCHER')">
            <mat-icon matListIcon>precision_manufacturing</mat-icon>
            <span>Dispatcher</span>
          </a>
          <a mat-list-item routerLink="/admin" routerLinkActive="active-link" *ngIf="auth.hasRole('ADMIN')">
            <mat-icon matListIcon>shield</mat-icon>
            <span>Admin</span>
          </a>
        </mat-nav-list>
      </mat-sidenav>
      <mat-sidenav-content>
        <div class="page-header">
          <div>
            <h1>Passenger Workspace</h1>
            <p>Search for routes, control reminder preferences, and stay ahead of alerts.</p>
          </div>
          <div class="state-pill">
            <mat-icon>account_circle</mat-icon>
            {{ auth.profileSnapshot?.username || 'Passenger' }}
          </div>
        </div>

        <div class="metric-grid">
          <mat-card class="metric-card">
            <h4>Active reminders</h4>
            <strong>{{ reminderForm.get('enabled')?.value ? 1 : 0 }}</strong>
            <span>Lead time: {{ reminderForm.get('leadMinutes')?.value }} min</span>
          </mat-card>
          <mat-card class="metric-card">
            <h4>Unread messages</h4>
            <strong>{{ unreadMessages }}</strong>
            <span>Updates from operations</span>
          </mat-card>
          <mat-card class="metric-card">
            <h4>Latest search results</h4>
            <strong>{{ results.length }}</strong>
            <span>matching stops</span>
          </mat-card>
          <mat-card class="metric-card">
            <h4>Live suggestions</h4>
            <strong>{{ suggestionCount }}</strong>
            <span>available as you type</span>
          </mat-card>
        </div>

        <div class="card-grid">
          <mat-card class="wide-card">
            <mat-card-header>
              <mat-card-title>Route & Stop Search</mat-card-title>
              <mat-card-subtitle>Live suggestions populate as you type</mat-card-subtitle>
              <span class="state-pill" *ngIf="searchError">Service degraded</span>
            </mat-card-header>
            <mat-card-content class="card-body-spacing">
              <form [formGroup]="searchForm" (ngSubmit)="runSearch()" class="search-form">
                <mat-form-field appearance="fill" floatLabel="always" class="flex-field">
                  <mat-label>Keyword</mat-label>
                  <input matInput formControlName="query" placeholder="Stop name, route number">
                  <mat-hint>Press enter to execute search</mat-hint>
                  <mat-error *ngIf="searchForm.invalid">Enter at least one keyword</mat-error>
                </mat-form-field>
                <button mat-raised-button color="primary" type="submit" [disabled]="searchForm.invalid || searchLoading" class="button-strong">
                  <mat-icon>search</mat-icon>
                  <span>{{ searchLoading ? 'Searching…' : 'Search network' }}</span>
                </button>
              </form>
              <mat-progress-bar *ngIf="searchLoading" mode="indeterminate"></mat-progress-bar>

              <section>
                <label class="section-heading">Suggested queries</label>
                <mat-chip-set aria-label="Autocomplete suggestions" class="chip-row">
                  <mat-chip *ngFor="let suggestion of suggestions$ | async" (click)="useSuggestion(suggestion.suggestion)" selectable="false">
                    {{ suggestion.suggestion }}
                  </mat-chip>
                </mat-chip-set>
              </section>

              <div *ngIf="searchError" class="error-banner">{{ searchError }}</div>
              <ng-container *ngIf="results.length; else searchEmpty">
                <mat-divider></mat-divider>
                <mat-selection-list>
                  <mat-list-option *ngFor="let result of results">
                    <div matLine class="result-title">{{ result.stopName }} • Route {{ result.routeNumber }}</div>
                    <div matLine class="muted">Match score: {{ result.score | number:'1.2-2' }}</div>
                  </mat-list-option>
                </mat-selection-list>
              </ng-container>
              <ng-template #searchEmpty>
                <div class="empty-state" *ngIf="searchExecuted && !searchLoading">
                  No routes found. Adjust the keyword or try a neighboring stop name.
                </div>
                <div class="empty-state" *ngIf="!searchExecuted">
                  Start typing to pull in suggestions from live traffic data.
                </div>
              </ng-template>
            </mat-card-content>
          </mat-card>

          <mat-card class="reminder-card">
            <mat-card-header>
              <mat-card-title>Reminder Preferences</mat-card-title>
              <mat-card-subtitle>Control notification lead times and quiet hours</mat-card-subtitle>
            </mat-card-header>
            <mat-card-content class="card-body-spacing">
              <form [formGroup]="reminderForm" (ngSubmit)="saveReminder()" class="reminder-form">
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Route ID</mat-label>
                  <input matInput formControlName="routeId" type="number" min="1">
                  <mat-error *ngIf="reminderForm.controls['routeId'].hasError('required')">Route ID is required</mat-error>
                </mat-form-field>
                <mat-slide-toggle formControlName="enabled">Notifications enabled</mat-slide-toggle>
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Lead minutes</mat-label>
                  <input matInput formControlName="leadMinutes" type="number" min="1">
                </mat-form-field>
                <div class="quiet-hours">
                  <mat-form-field appearance="fill" floatLabel="always">
                    <mat-label>DND Start</mat-label>
                    <input matInput formControlName="dndStart" placeholder="22:00">
                  </mat-form-field>
                  <mat-form-field appearance="fill" floatLabel="always">
                    <mat-label>DND End</mat-label>
                    <input matInput formControlName="dndEnd" placeholder="07:00">
                  </mat-form-field>
                </div>
                <div class="button-row">
                  <button mat-raised-button color="accent" type="submit" [disabled]="reminderForm.invalid || preferencesSaving" class="button-strong">
                    <mat-icon>save</mat-icon>
                    {{ preferencesSaving ? 'Saving...' : 'Save preferences' }}
                  </button>
                </div>
                <mat-progress-bar *ngIf="preferencesSaving" mode="indeterminate"></mat-progress-bar>
                <p class="muted" *ngIf="preferenceSavedAt">Last saved {{ preferenceSavedAt | date:'shortTime' }}</p>
              </form>
            </mat-card-content>
          </mat-card>

          <mat-card class="wide-card message-card">
            <mat-card-header>
              <mat-card-title>Message Center</mat-card-title>
              <mat-card-subtitle>Network-wide broadcasts and updates</mat-card-subtitle>
              <div class="button-row">
                <button mat-stroked-button color="primary" (click)="loadMessages()" [disabled]="messagesLoading" class="button-strong">
                  <mat-icon>refresh</mat-icon>
                  Refresh
                </button>
              </div>
            </mat-card-header>
            <mat-progress-bar *ngIf="messagesLoading" mode="indeterminate"></mat-progress-bar>
            <mat-card-content>
              <div class="error-banner" *ngIf="messagesError">{{ messagesError }}</div>
              <mat-accordion *ngIf="messages.length; else noMessages">
                <mat-expansion-panel *ngFor="let msg of messages">
                  <mat-expansion-panel-header>
                    <mat-panel-title>
                      {{ msg.category }} — {{ msg.createdAt | date:'short' }}
                    </mat-panel-title>
                    <mat-panel-description>
                      <mat-chip [color]="msg.read ? 'primary' : 'warn'" selected>
                        {{ msg.read ? 'Acknowledged' : 'Unseen' }}
                      </mat-chip>
                    </mat-panel-description>
                  </mat-expansion-panel-header>
                  <p class="message-body">{{ msg.content }}</p>
                  <button mat-stroked-button color="primary" (click)="markRead(msg)" [disabled]="msg.read || readingMessageId === msg.id" class="button-strong">
                    {{ readingMessageId === msg.id ? 'Updating...' : 'Mark as read' }}
                  </button>
                </mat-expansion-panel>
              </mat-accordion>
              <ng-template #noMessages>
                <div class="empty-state" *ngIf="!messagesLoading">
                  Inbox is clear. Dispatch will notify you when new alerts arrive.
                </div>
              </ng-template>
            </mat-card-content>
          </mat-card>
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    mat-sidenav-content {
      padding: 32px;
    }
    .search-form {
      display: flex;
      gap: 12px;
      align-items: flex-end;
      flex-wrap: wrap;
    }
    .flex-field {
      flex: 2 1 320px;
    }
    .quiet-hours {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
      gap: 12px;
    }
    .muted {
      color: #6b7280;
      margin: 8px 0 0;
      font-size: 0.85rem;
    }
    .error-banner {
      margin-top: 12px;
      padding: 8px 12px;
      border-radius: 6px;
      background: #fee2e2;
      color: #991b1b;
      font-size: 0.85rem;
    }
    .wide-card {
      grid-column: span 2;
    }
    .card-body-spacing {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    @media (max-width: 960px) {
      .wide-card {
        grid-column: span 1;
      }
      mat-sidenav {
        width: 200px;
      }
    }
    .result-title {
      font-weight: 600;
    }
    .chip-row {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
    .message-body {
      margin: 0 0 12px;
      line-height: 1.5;
    }
    .reminder-card {
      display: flex;
      flex-direction: column;
      justify-content: stretch;
    }
    .message-card .mat-expansion-panel {
      margin-bottom: 8px;
    }
  `]
})
export class PassengerDashboardComponent {
  results: SearchResult[] = [];
  messages: Message[] = [];
  suggestions$: Observable<{ suggestion: string }[]> = of([] as any);
  searchForm: FormGroup;
  reminderForm: FormGroup;
  searchLoading = false;
  searchError = '';
  searchExecuted = false;
  preferencesSaving = false;
  preferenceSavedAt: Date | null = null;
  messagesLoading = false;
  messagesError = '';
  readingMessageId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private passenger: PassengerService,
    private snack: MatSnackBar,
    public auth: AuthService
  ) {
    this.searchForm = this.fb.group({ query: ['', Validators.required] });
    this.reminderForm = this.fb.group({
      routeId: [1, Validators.required],
      enabled: [true],
      leadMinutes: [10, Validators.required],
      dndStart: ['22:00', Validators.required],
      dndEnd: ['07:00', Validators.required]
    });
    this.suggestions$ = this.searchForm.get('query')!.valueChanges.pipe(
      debounceTime(200),
      switchMap(value => value ? this.passenger.autocomplete(value) : of([])),
      tap(list => this.suggestionCount = list.length)
    );
    this.loadMessages();
    this.loadPreferences();
  }

  suggestionCount = 0;

  get unreadMessages(): number {
    return this.messages.filter(msg => !msg.read).length;
  }

  useSuggestion(value: string) {
    this.searchForm.patchValue({ query: value });
    this.runSearch();
  }

  runSearch() {
    if (this.searchForm.invalid) { return; }
    this.searchLoading = true;
    this.searchError = '';
    this.searchExecuted = true;
    this.passenger.search(this.searchForm.value.query!).pipe(
      finalize(() => this.searchLoading = false)
    ).subscribe({
      next: results => this.results = results,
      error: () => {
        this.results = [];
        this.searchError = 'Unable to reach routing service. Try again in a few seconds.';
      }
    });
  }

  loadPreferences() {
    this.passenger.listPreferences().subscribe(preferences => {
      if (preferences.length) {
        this.reminderForm.patchValue(preferences[0]);
      }
    });
  }

  saveReminder() {
    if (this.reminderForm.invalid) { return; }
    this.preferencesSaving = true;
    this.passenger.savePreference(this.reminderForm.value as ReminderPreference).pipe(
      finalize(() => this.preferencesSaving = false)
    ).subscribe({
      next: () => {
        this.preferenceSavedAt = new Date();
        this.snack.open('Reminder updated', 'dismiss', { duration: 2000 });
      },
      error: () => this.snack.open('Failed to save reminder', 'dismiss', { duration: 3000 })
    });
  }

  loadMessages() {
    this.messagesLoading = true;
    this.messagesError = '';
    this.passenger.messages().pipe(
      finalize(() => this.messagesLoading = false)
    ).subscribe({
      next: msgs => this.messages = msgs,
      error: () => this.messagesError = 'Cannot reach messaging service right now.'
    });
  }

  markRead(msg: Message) {
    this.readingMessageId = msg.id;
    this.passenger.markRead(msg.id).pipe(
      finalize(() => this.readingMessageId = null)
    ).subscribe(() => this.loadMessages());
  }
}
