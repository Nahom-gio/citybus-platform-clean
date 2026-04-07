import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { WorkflowTask } from '../models/workflow-task.model';

@Injectable({ providedIn: 'root' })
export class WorkflowClientService {
  private base = `${environment.apiUrl}/api/workflows`;

  constructor(private http: HttpClient) {}

  tasks(): Observable<WorkflowTask[]> {
    return this.http.get<WorkflowTask[]>(`${this.base}/tasks`);
  }

  act(taskId: number, action: string, comment?: string) {
    return this.http.post<void>(`${this.base}/tasks/${taskId}/actions`, { action, comment });
  }

  batch(taskIds: number[], action: string, comment?: string) {
    return this.http.post<void>(`${this.base}/tasks/batch`, { taskIds, action, comment });
  }
}
