import { PaymentStatus } from '../../../shared/enums/payment-status.enum';
import { PaymentMethod } from '../../../shared/enums/payment-method.enum';
import { PaymentCondition } from '../../../shared/enums/payment-condition.enum';
import { InstallmentStatus } from '../../../shared/enums/installment-status.enum';
import { Status } from '../../../shared/enums/status';

export interface SalesItemInsertDto {
  batchId: number;
  quantity: number;
}

export interface SalesInsertDto {
  farmerId: number;
  items: SalesItemInsertDto[];
  paymentMethod?: PaymentMethod | string;
  paymentCondition?: PaymentCondition | string;
  installmentCount?: number;
  firstDueDate?: string;
  intervalDays?: number;
  immediatePayment?: boolean;
}

export interface SalesItemDto {
  productName: string;
  batchCode: string;
  measureUnit: string;
  quantity: number;
  unitPrice: number;
  itemTotalValue: number;
}

export interface PurchaseInstallmentItem {
  id: number;
  installmentNumber: number;
  dueDate: string;
  paymentDate?: string | null;
  value: number;
  status: InstallmentStatus | string;
  statusDescription: string;
}

export interface SalesDto {
  id: number;
  uuid: string;
  clientName: string;
  clientDocument?: string | null;
  clientBirthDate?: string | null;
  clientStatus: Status | string;
  totalValue: number;
  purchaseDate: string;
  paymentStatus: PaymentStatus | string;
  paymentStatusDescription: string;
  paymentMethod?: PaymentMethod | string;
  paymentMethodDescription?: string;
  paymentCondition?: PaymentCondition | string;
  paymentConditionDescription?: string;
  items: SalesItemDto[];
  installments?: PurchaseInstallmentItem[];
}

export interface SalesTableItem {
  id: number;
  uuid: string;
  clientName: string;
  purchaseDate: string;
  totalValue: number;
  paymentStatus: PaymentStatus | string;
  paymentStatusDescription: string;
  paymentMethod?: PaymentMethod | string;
  paymentMethodDescription?: string;
  paymentCondition?: PaymentCondition | string;
  paymentConditionDescription?: string;
  installmentCount?: number;
}

export interface RecentSaleItem {
  id: number;
  productName: string;
  purchaseDate: string;
  totalValue: number;
}

export interface SaleClientPreview {
  id: number;
  legalName: string;
  documentNumber: string;
  birthDate?: string;
  status: Status | string;
}

export interface SaleCartItem {
  batchId: number;
  batchCode: string;
  productId: number;
  productName: string;
  availableStock: number;
  unitPrice: number;
  quantity: number;
  measureUnit: string;
  totalPrice: number;
}

export interface PurchaseInstallmentAlertItem {
  installmentId: number;
  purchaseId: number;
  receiptCode: string;
  clientName: string;
  installmentNumber: number;
  dueDate: string;
  value: number;
  status: string;
  statusDescription: string;
  daysDifference: number;
}

export interface InstallmentAlertsDto {
  upcomingInstallments: PurchaseInstallmentAlertItem[];
  overdueInstallments: PurchaseInstallmentAlertItem[];
  upcomingTotalValue: number;
  overdueTotalValue: number;
  upcomingCount: number;
  overdueCount: number;
}

export interface RefundSaleDto {
  reason: string;
}
