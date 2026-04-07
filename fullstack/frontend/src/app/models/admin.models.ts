export interface NotificationTemplateModel {
  id?: number;
  name: string;
  category: string;
  subject: string;
  body: string;
}

export interface FieldDictionaryModel {
  id?: number;
  category: string;
  dictKey: string;
  dictValue: string;
  version: string;
}

export interface CleaningRuleModel {
  id?: number;
  name: string;
  fieldName: string;
  ruleType: string;
  configJson: string;
  active: boolean;
}
