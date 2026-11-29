export interface RfvClusterSummaryDto {
  cluster: string;
  label: string;
  count: number;
  percentage: number;
  totalRevenue: number;
}

export interface ClientRfvDto {
  clientId: number;
  clientName: string;
  recencyDays: number;
  frequency: number;
  monetary: number;
  cluster: string;
  clusterLabel: string;
}

export interface CustomerDashboardDto {
  totalClients: number;
  activeClients: number;
  retentionRate: number;
  repurchaseRate: number;
  churnRiskCount: number;
  rfvClusters: RfvClusterSummaryDto[];
  clients: ClientRfvDto[];
}
