export interface MonthlySalesDto {
  year: number;
  month: number;
  monthLabel: string;
  totalValue: number;
  salesCount: number;
}

export interface TopSellingProductDto {
  productId: number;
  productName: string;
  totalQuantitySold: number;
  totalRevenue?: number;
  measureUnit: string;
  abcClass?: string;
}

export interface TopClientDto {
  clientId: number;
  clientName: string;
  totalPurchased: number;
  ordersCount: number;
  abcClass: string;
}

export interface SalesDashboardDto {
  totalRevenue: number;
  growthMoM: number;
  growthYoY: number;
  averageTicket: number;
  ticketMoM: number;
  itemsPerOrder: number;
  itemsPerOrderMoM: number;
  defaultRate: number;
  defaultRateMoM: number;
  monthlySales: MonthlySalesDto[];
  topSellingProducts: TopSellingProductDto[];
  topClients: TopClientDto[];
}
