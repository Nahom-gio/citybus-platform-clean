import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { finalize } from 'rxjs/operators';
import { AdminService } from '../../services/admin.service';
import { CleaningRuleModel, FieldDictionaryModel, NotificationTemplateModel } from '../../models/admin.models';
import { DiagnosticsAlertDto } from '../../models/diagnostics.model';

@Component({
  selector: 'app-admin-dashboard',
  template: `
    <section>
      <div class="page-header">
        <div>
          <h1>Admin Control Center</h1>
          <p>Adjust scoring models, templates, and diagnostics safeguards.</p>
        </div>
        <button mat-raised-button color="primary" (click)="loadAll()" class="button-strong">
          <mat-icon>sync</mat-icon>
          Sync data
        </button>
      </div>

      <div class="metric-grid">
        <mat-card class="metric-card">
          <h4>Templates</h4>
          <strong>{{ templates.length }}</strong>
          <span>Notification blueprints</span>
        </mat-card>
        <mat-card class="metric-card">
          <h4>Dictionaries</h4>
          <strong>{{ dictionaries.length }}</strong>
          <span>Normalization keys</span>
        </mat-card>
        <mat-card class="metric-card">
          <h4>Cleaning rules</h4>
          <strong>{{ rules.length }}</strong>
          <span>Active governance policies</span>
        </mat-card>
        <mat-card class="metric-card">
          <h4>Alerts</h4>
          <strong>{{ alerts.length }}</strong>
          <span>Diagnostics queue</span>
        </mat-card>
      </div>

      <mat-tab-group>
        <mat-tab label="Weights & Templates">
          <div class="tab-grid">
            <mat-card>
              <mat-card-header>
                <mat-card-title>Search ranking weights</mat-card-title>
                <mat-card-subtitle>Balance route frequency vs. popularity</mat-card-subtitle>
              </mat-card-header>
              <mat-card-content>
                <form [formGroup]="weightsForm" (ngSubmit)="saveWeights()" class="form-inline">
                  <mat-form-field appearance="fill" floatLabel="always">
                    <mat-label>Frequency weight</mat-label>
                    <input matInput formControlName="frequency" type="number" step="0.1" min="0" max="1">
                  </mat-form-field>
                  <mat-form-field appearance="fill" floatLabel="always">
                    <mat-label>Popularity weight</mat-label>
                    <input matInput formControlName="popularity" type="number" step="0.1" min="0" max="1">
                  </mat-form-field>
                  <button mat-raised-button color="primary" type="submit" [disabled]="weightsForm.invalid || weightsSaving" class="button-strong">
                    {{ weightsSaving ? 'Updating...' : 'Update model' }}
                  </button>
                </form>
                <mat-progress-bar *ngIf="weightsSaving" mode="indeterminate"></mat-progress-bar>
              </mat-card-content>
            </mat-card>

            <mat-card class="wide-card">
              <mat-card-header>
                <mat-card-title>Notification templates</mat-card-title>
                <button mat-raised-button color="accent" (click)="addTemplate()" class="button-strong">New template</button>
              </mat-card-header>
              <mat-table [dataSource]="templates" class="mat-elevation-z1">
                <ng-container matColumnDef="name">
                  <th mat-header-cell *matHeaderCellDef>Name</th>
                  <td mat-cell *matCellDef="let t">{{ t.name }}</td>
                </ng-container>
                <ng-container matColumnDef="category">
                  <th mat-header-cell *matHeaderCellDef>Category</th>
                  <td mat-cell *matCellDef="let t">{{ t.category }}</td>
                </ng-container>
                <ng-container matColumnDef="actions">
                  <th mat-header-cell *matHeaderCellDef>Actions</th>
                  <td mat-cell *matCellDef="let t">
                    <button mat-button (click)="editTemplate(t)">Edit</button>
                  </td>
                </ng-container>
                <tr mat-header-row *matHeaderRowDef="['name','category','actions']"></tr>
                <tr mat-row *matRowDef="let row; columns: ['name','category','actions'];"></tr>
              </mat-table>
            </mat-card>

            <mat-card *ngIf="selectedTemplate" class="wide-card">
              <mat-card-header>
                <mat-card-title>{{ templateForm.value.id ? 'Edit template' : 'Create template' }}</mat-card-title>
              </mat-card-header>
              <mat-card-content>
                <form [formGroup]="templateForm" (ngSubmit)="saveTemplate()" class="template-form">
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Name</mat-label>
                  <input matInput formControlName="name">
                </mat-form-field>
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Category</mat-label>
                  <input matInput formControlName="category">
                </mat-form-field>
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Subject</mat-label>
                  <input matInput formControlName="subject">
                </mat-form-field>
                <mat-form-field appearance="fill" floatLabel="always">
                  <mat-label>Body</mat-label>
                  <textarea matInput formControlName="body" rows="4"></textarea>
                </mat-form-field>
                  <button mat-raised-button color="accent" type="submit" [disabled]="templateForm.invalid || templateSaving" class="button-strong">
                    {{ templateSaving ? 'Saving...' : 'Save template' }}
                  </button>
                </form>
                <mat-progress-bar *ngIf="templateSaving" mode="indeterminate"></mat-progress-bar>
              </mat-card-content>
            </mat-card>
          </div>
        </mat-tab>

        <mat-tab label="Data governance">
          <div class="tab-grid">
            <mat-card class="wide-card">
              <mat-card-header>
                <mat-card-title>Field dictionaries</mat-card-title>
                <button mat-stroked-button (click)="addDictionary()" [disabled]="dictionarySaving" class="button-strong">
                  Add entry
                </button>
              </mat-card-header>
              <mat-progress-bar *ngIf="dictionarySaving" mode="indeterminate"></mat-progress-bar>
              <mat-card-content>
                <mat-list>
                  <mat-list-item *ngFor="let dict of dictionaries">
                    <mat-icon matListIcon>library_books</mat-icon>
                    <div matLine>{{ dict.category }} • {{ dict.dictKey }} → {{ dict.dictValue }}</div>
                    <div matLine class="muted">v{{ dict.version }}</div>
                  </mat-list-item>
                </mat-list>
              </mat-card-content>
            </mat-card>

            <mat-card class="wide-card">
              <mat-card-header>
                <mat-card-title>Cleaning rules</mat-card-title>
                <button mat-stroked-button (click)="addRule()" [disabled]="ruleSaving" class="button-strong">Add rule</button>
              </mat-card-header>
              <mat-progress-bar *ngIf="ruleSaving" mode="indeterminate"></mat-progress-bar>
              <mat-card-content>
                <mat-list>
                  <mat-list-item *ngFor="let rule of rules">
                    <mat-icon matListIcon>rule</mat-icon>
                    <div matLine>{{ rule.name }} • {{ rule.fieldName }}</div>
                    <div matLine class="muted">{{ rule.ruleType }}</div>
                  </mat-list-item>
                </mat-list>
              </mat-card-content>
            </mat-card>
          </div>
        </mat-tab>

        <mat-tab label="Diagnostics">
          <mat-card>
            <mat-card-header>
              <mat-card-title>Diagnostics & Backups</mat-card-title>
              <div class="action-row">
                <button mat-stroked-button (click)="loadDiagnostics()" [disabled]="diagnosticsLoading" class="button-strong">
                  Refresh alerts
                </button>
                <button mat-raised-button color="warn" (click)="triggerBackup()" class="button-strong">Trigger backup</button>
              </div>
            </mat-card-header>
            <mat-progress-bar *ngIf="diagnosticsLoading" mode="indeterminate"></mat-progress-bar>
            <mat-card-content>
              <div class="queue-pill" *ngIf="queueStats">
                <span>Pending <strong>{{ queueStats.pending }}</strong></span>
                <span>Processing <strong>{{ queueStats.processing }}</strong></span>
                <span>Failed <strong>{{ queueStats.failed }}</strong></span>
              </div>
              <mat-accordion *ngIf="alerts.length; else noAlerts">
                <mat-expansion-panel *ngFor="let alert of alerts">
                  <mat-expansion-panel-header>
                    <mat-panel-title>{{ alert.type }}</mat-panel-title>
                    <mat-panel-description>
                      <mat-chip [color]="alert.severity === 'CRITICAL' ? 'warn' : 'primary'" selected>
                        {{ alert.severity }}
                      </mat-chip>
                    </mat-panel-description>
                  </mat-expansion-panel-header>
                  <pre class="alert-payload">{{ alert.payload }}</pre>
                </mat-expansion-panel>
              </mat-accordion>
              <ng-template #noAlerts>
                <div class="empty-state">No diagnostics issues reported.</div>
              </ng-template>
            </mat-card-content>
          </mat-card>
        </mat-tab>
      </mat-tab-group>
    </section>
  `,
  styles: [`
    .form-inline { display:flex; gap:16px; flex-wrap:wrap; align-items:flex-end; }
    .tab-grid { display:grid; gap:24px; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); }
    .wide-card { grid-column: span 2; }
    @media (max-width: 960px) { .wide-card { grid-column: span 1; } }
    .template-form { display:grid; gap:16px; }
    .queue-pill { display:flex; gap:24px; margin:16px 0; flex-wrap:wrap; }
    .queue-pill span { font-size:0.9rem; color:#4b5563; }
    .queue-pill strong { color:#111827; margin-left:4px; }
    .alert-payload { background:#0f172a; color:#e2e8f0; padding:12px; border-radius:8px; overflow:auto; }
    .action-row { display:flex; gap:12px; align-items:center; flex-wrap:wrap; }
  `]
})
export class AdminDashboardComponent {
  weightsForm: FormGroup;
  templateForm: FormGroup;

  templates: NotificationTemplateModel[] = [];
  dictionaries: FieldDictionaryModel[] = [];
  rules: CleaningRuleModel[] = [];
  alerts: DiagnosticsAlertDto[] = [];
  queueStats: { pending: number; processing: number; failed: number } | null = null;
  selectedTemplate: NotificationTemplateModel | null = null;
  weightsSaving = false;
  templateSaving = false;
  dictionarySaving = false;
  ruleSaving = false;
  diagnosticsLoading = false;

  constructor(private fb: FormBuilder, private admin: AdminService, private snack: MatSnackBar) {
    this.weightsForm = this.fb.group({ frequency: [0.6, Validators.required], popularity: [0.4, Validators.required] });
    this.templateForm = this.fb.group({
      id: [null],
      name: ['', Validators.required],
      category: ['', Validators.required],
      subject: ['', Validators.required],
      body: ['', Validators.required]
    });
    this.loadAll();
  }

  loadAll() {
    this.admin.templates().subscribe(t => this.templates = t);
    this.admin.dictionaries().subscribe(d => this.dictionaries = d);
    this.admin.rules().subscribe(r => this.rules = r);
    this.loadDiagnostics();
  }

  saveWeights() {
    if (this.weightsForm.invalid) { return; }
    const { frequency, popularity } = this.weightsForm.value;
    this.weightsSaving = true;
    this.admin.updateWeights(frequency!, popularity!).pipe(
      finalize(() => this.weightsSaving = false)
    ).subscribe({
      next: () => this.snack.open('Weights updated', 'dismiss', { duration: 2000 }),
      error: () => this.snack.open('Failed to update weights', 'dismiss', { duration: 3000 })
    });
  }

  addTemplate() {
    this.selectedTemplate = { name: '', category: '', subject: '', body: '' };
    this.templateForm.reset({ id: null, name: '', category: '', subject: '', body: '' });
  }

  editTemplate(template: NotificationTemplateModel) {
    this.selectedTemplate = template;
    this.templateForm.patchValue({
      id: template.id ?? null,
      name: template.name,
      category: template.category,
      subject: template.subject,
      body: template.body
    });
  }

  saveTemplate() {
    if (this.templateForm.invalid) { return; }
    const formValue = this.templateForm.value;
    const payload: NotificationTemplateModel = {
      id: formValue.id ?? undefined,
      name: formValue.name!,
      category: formValue.category!,
      subject: formValue.subject!,
      body: formValue.body!
    };
    this.templateSaving = true;
    this.admin.saveTemplate(payload).pipe(
      finalize(() => this.templateSaving = false)
    ).subscribe({
      next: () => {
        this.snack.open('Template saved', 'dismiss', { duration: 2000 });
        this.loadAll();
      },
      error: () => this.snack.open('Template could not be saved', 'dismiss', { duration: 3000 })
    });
  }

  addDictionary() {
    const entry: FieldDictionaryModel = { category: 'stop_name', dictKey: 'St', dictValue: 'Street', version: '1.0' };
    this.dictionarySaving = true;
    this.admin.saveDictionary(entry).pipe(
      finalize(() => this.dictionarySaving = false)
    ).subscribe(() => this.loadAll());
  }

  addRule() {
    const rule: CleaningRuleModel = { name: 'Area Normalizer', fieldName: 'area', ruleType: 'NORMALIZE_AREA', configJson: '{"unit":"sqft"}', active: true };
    this.ruleSaving = true;
    this.admin.saveRule(rule).pipe(
      finalize(() => this.ruleSaving = false)
    ).subscribe(() => this.loadAll());
  }

  loadDiagnostics() {
    this.diagnosticsLoading = true;
    this.admin.alerts().subscribe(alerts => this.alerts = alerts);
    this.admin.queueStats().pipe(
      finalize(() => this.diagnosticsLoading = false)
    ).subscribe(stats => this.queueStats = stats);
  }

  triggerBackup() {
    this.admin.triggerBackup().subscribe(() => this.snack.open('Backup triggered', 'dismiss', { duration: 2000 }));
  }
}
