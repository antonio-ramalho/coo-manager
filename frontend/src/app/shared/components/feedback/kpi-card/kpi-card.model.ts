/**
 * Metadados para exibição do botão e popover explicativo da métrica via CDK Overlay.
 */
export interface KpiMetricTooltip {
  title: string;
  description: string;
  recommendation?: string;
}

/**
 * Variantes de estilo e cor para o contêiner do ícone do card de KPI.
 */
export type KpiIconVariant =
  | 'revenue'
  | 'ticket'
  | 'basket'
  | 'turnover'
  | 'coverage'
  | 'margin'
  | 'gmroi'
  | 'loss'
  | 'default'
  | 'active'
  | 'retention'
  | 'repurchase'
  | 'churn'
  | 'neutral';
