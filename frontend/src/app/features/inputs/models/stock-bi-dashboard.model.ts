export interface StockLossDetailDto {
  batchId: number;
  batchCode: string;
  productName: string;
  lossQuantity: number;
  costPrice: number;
  totalLossValue: number;
  reason: string;
  expirationDate: string;
}

export interface StockBiDashboardDto {
  turnoverRate: number;
  coverageDays: number;
  lossRate: number;
  grossMargin: number;
  gmroi: number;
  defaultRate: number;
  totalStockValue: number;
  totalLossValue: number;
  topLossBatches: StockLossDetailDto[];
}
