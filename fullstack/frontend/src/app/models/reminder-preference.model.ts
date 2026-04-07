export interface ReminderPreference {
  routeId: number;
  enabled: boolean;
  leadMinutes: number;
  dndStart: string;
  dndEnd: string;
}
