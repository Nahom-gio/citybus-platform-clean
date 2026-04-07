import { Component } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { finalize } from 'rxjs/operators';
import { WorkflowClientService } from '../../services/workflow.service';
import { WorkflowTask } from '../../models/workflow-task.model';

@Component({
  selector: 'app-dispatcher-dashboard',
  template: `
    <section>
      <div class="page-header">
        <div>
          <h1>Dispatcher Operations</h1>
          <p>Monitor escalations, distribute work, and keep workflows moving.</p>
        </div>
        <button mat-raised-button color="primary" (click)="load()" [disabled]="loading" class="button-strong">
          <mat-icon>refresh</mat-icon>
          Refresh queue
        </button>
      </div>
      <div class="metric-grid">
        <mat-card class="metric-card">
          <h4>Open tasks</h4>
          <strong>{{ tasks.length }}</strong>
          <span>All workflow nodes</span>
        </mat-card>
        <mat-card class="metric-card">
          <h4>Escalations</h4>
          <strong>{{ overdueTasks.length }}</strong>
          <span>Need immediate attention</span>
        </mat-card>
        <mat-card class="metric-card">
          <h4>Due this hour</h4>
          <strong>{{ dueSoonCount }}</strong>
          <span>Within 60 minutes</span>
        </mat-card>
      </div>

        <mat-card class="alerts-card" *ngIf="overdueTasks.length">
          <mat-card-title>Alert panel</mat-card-title>
          <mat-card-subtitle>Tasks that exceeded their SLA</mat-card-subtitle>
        <mat-list>
          <mat-list-item *ngFor="let task of overdueTasks">
            <mat-icon matListIcon color="warn">warning</mat-icon>
            <div matLine>{{ task.nodeKey }} • {{ task.status }}</div>
            <div matLine class="muted">Due {{ task.dueAt | date:'short' }}</div>
          </mat-list-item>
        </mat-list>
      </mat-card>

      <mat-card>
        <mat-card-header>
          <mat-card-title>Workflow queue</mat-card-title>
          <mat-card-subtitle>Filter by status to focus your lane</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <mat-button-toggle-group [value]="filterStatus" (change)="setFilter($event.value)">
            <mat-button-toggle *ngFor="let status of statusOptions" [value]="status">{{ status }}</mat-button-toggle>
          </mat-button-toggle-group>
        </mat-card-content>
        <mat-progress-bar *ngIf="loading" mode="indeterminate"></mat-progress-bar>
        <div class="error-banner" *ngIf="error">{{ error }}</div>
        <div class="empty-state" *ngIf="!loading && !filteredTasks.length">Queue is clear for this filter.</div>

        <table mat-table [dataSource]="filteredTasks" class="mat-elevation-z1" *ngIf="filteredTasks.length">
          <ng-container matColumnDef="node">
            <th mat-header-cell *matHeaderCellDef>Node</th>
            <td mat-cell *matCellDef="let task">{{ task.nodeKey }}</td>
          </ng-container>
          <ng-container matColumnDef="due">
            <th mat-header-cell *matHeaderCellDef>Due</th>
            <td mat-cell *matCellDef="let task">
              {{ task.dueAt | date:'short' }}
              <mat-chip color="warn" *ngIf="task.escalated" selected>Escalated</mat-chip>
            </td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let task">
              <mat-chip color="primary" selected>{{ task.status }}</mat-chip>
            </td>
          </ng-container>
          <ng-container matColumnDef="actions">
            <th mat-header-cell *matHeaderCellDef>Actions</th>
            <td mat-cell *matCellDef="let task">
            <div class="table-actions">
              <button mat-stroked-button (click)="act(task, 'APPROVE')" [disabled]="actingTaskId === task.id" class="button-strong">Approve</button>
              <button mat-stroked-button color="warn" (click)="act(task, 'REJECT')" [disabled]="actingTaskId === task.id" class="button-strong">Reject</button>
              <button mat-stroked-button color="accent" (click)="act(task, 'RETURN')" [disabled]="actingTaskId === task.id" class="button-strong">Return</button>
            </div>
          </td>
        </ng-container>
          <tr mat-header-row *matHeaderRowDef="displayed"></tr>
          <tr mat-row *matRowDef="let row; columns: displayed;"></tr>
        </table>
      </mat-card>
    </section>
  `,
  styles: [`
    .alerts-card mat-list-item {
      border-bottom: 1px solid rgba(15,23,42,0.06);
    }
    .table-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
    table {
      width: 100%;
    }
  `]
})
export class DispatcherDashboardComponent {
  tasks: WorkflowTask[] = [];
  displayed = ['node', 'due', 'status', 'actions'];
  loading = false;
  error = '';
  filterStatus = 'ALL';
  statusOptions: string[] = ['ALL'];
  actingTaskId: number | null = null;

  constructor(private workflow: WorkflowClientService, private snack: MatSnackBar) {
    this.load();
  }

  load() {
    this.loading = true;
    this.error = '';
    this.workflow.tasks().pipe(
      finalize(() => this.loading = false)
    ).subscribe({
      next: tasks => {
        this.tasks = tasks;
        this.updateStatusOptions();
      },
      error: () => this.error = 'Unable to load workflow queue. Retry shortly.'
    });
  }

  act(task: WorkflowTask, action: string) {
    this.actingTaskId = task.id;
    this.workflow.act(task.id, action).pipe(
      finalize(() => this.actingTaskId = null)
    ).subscribe({
      next: () => {
        this.snack.open(`Task ${action.toLowerCase()}ed`, 'dismiss', { duration: 2000 });
        this.load();
      }
    });
  }

  setFilter(status: string) {
    this.filterStatus = status;
  }

  get filteredTasks(): WorkflowTask[] {
    if (this.filterStatus === 'ALL') {
      return this.tasks;
    }
    return this.tasks.filter(task => task.status === this.filterStatus);
  }

  get overdueTasks(): WorkflowTask[] {
    const now = new Date().getTime();
    return this.tasks.filter(task => task.escalated || (task.dueAt && new Date(task.dueAt).getTime() < now));
  }

  get dueSoonCount(): number {
    const hourAhead = new Date().getTime() + (60 * 60 * 1000);
    return this.tasks.filter(task => {
      const due = task.dueAt ? new Date(task.dueAt).getTime() : 0;
      return due > Date.now() && due <= hourAhead;
    }).length;
  }

  private updateStatusOptions() {
    const unique = Array.from(new Set(this.tasks.map(t => t.status))).filter(Boolean);
    this.statusOptions = ['ALL', ...unique];
  }
}
