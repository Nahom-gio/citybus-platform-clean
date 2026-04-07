import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CleaningRuleModel, FieldDictionaryModel, NotificationTemplateModel } from '../models/admin.models';
import { DiagnosticsAlertDto } from '../models/diagnostics.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private base = `${environment.apiUrl}/api/admin`;

  constructor(private http: HttpClient) {}

  updateWeights(freq: number, pop: number) {
    return this.http.put<void>(`${this.base}/settings/ranking-weights`, { frequencyWeight: freq, popularityWeight: pop });
  }

  templates(): Observable<NotificationTemplateModel[]> {
    return this.http.get<NotificationTemplateModel[]>(`${this.base}/templates`);
  }

  saveTemplate(template: NotificationTemplateModel) {
    return template.id
      ? this.http.put<NotificationTemplateModel>(`${this.base}/templates/${template.id}`, template)
      : this.http.post<NotificationTemplateModel>(`${this.base}/templates`, template);
  }

  dictionaries(): Observable<FieldDictionaryModel[]> {
    return this.http.get<FieldDictionaryModel[]>(`${this.base}/dictionaries`);
  }

  saveDictionary(dictionary: FieldDictionaryModel) {
    return dictionary.id
      ? this.http.put<FieldDictionaryModel>(`${this.base}/dictionaries/${dictionary.id}`, dictionary)
      : this.http.post<FieldDictionaryModel>(`${this.base}/dictionaries`, dictionary);
  }

  rules(): Observable<CleaningRuleModel[]> {
    return this.http.get<CleaningRuleModel[]>(`${this.base}/cleaning-rules`);
  }

  saveRule(rule: CleaningRuleModel) {
    return rule.id
      ? this.http.put<CleaningRuleModel>(`${this.base}/cleaning-rules/${rule.id}`, rule)
      : this.http.post<CleaningRuleModel>(`${this.base}/cleaning-rules`, rule);
  }

  alerts(): Observable<DiagnosticsAlertDto[]> {
    return this.http.get<DiagnosticsAlertDto[]>(`${this.base}/diagnostics/alerts`);
  }

  queueStats() {
    return this.http.get<{ pending: number; processing: number; failed: number }>(`${this.base}/diagnostics/queue`);
  }

  triggerBackup() {
    return this.http.post(`${this.base}/backups/trigger`, {}, { responseType: 'text' });
  }
}
