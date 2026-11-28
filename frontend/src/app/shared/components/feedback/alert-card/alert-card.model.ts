export interface AlertCardItem {
  id: number;
  primaryText: string;
  tagText: string;
  tagVariant?: 'upcoming' | 'overdue' | 'neutral';
  valueText: string;
  isAlertValue?: boolean;
}
