import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SearchResult } from '../models/search-result.model';
import { ReminderPreference } from '../models/reminder-preference.model';
import { Message } from '../models/message.model';

@Injectable({ providedIn: 'root' })
export class PassengerService {
  private base = `${environment.apiUrl}/api/passenger`;

  constructor(private http: HttpClient) {}

  search(query: string): Observable<SearchResult[]> {
    return this.http.post<SearchResult[]>(`${this.base}/search`, { query });
  }

  autocomplete(query: string) {
    return this.http.get<{ stopId: number; suggestion: string }[]>(`${this.base}/autocomplete`, { params: { q: query } });
  }

  listPreferences(): Observable<ReminderPreference[]> {
    return this.http.get<ReminderPreference[]>(`${this.base}/reminders`);
  }

  savePreference(pref: ReminderPreference): Observable<ReminderPreference> {
    return this.http.put<ReminderPreference>(`${this.base}/reminders`, pref);
  }

  messages(): Observable<Message[]> {
    return this.http.get<Message[]>(`${this.base}/messages`);
  }

  markRead(id: number) {
    return this.http.post<void>(`${this.base}/messages/${id}/read`, {});
  }
}
