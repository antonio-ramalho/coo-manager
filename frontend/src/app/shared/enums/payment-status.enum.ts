export enum PaymentStatus {
  PAID = 'PAID',
  PARTIALLY_PAID = 'PARTIALLY_PAID',
  PENDING = 'PENDING',
  CANCELED = 'CANCELED',
  COMPLETED = 'COMPLETED',
  REFUNDED = 'REFUNDED',
}

export const PAYMENT_STATUS_LABELS: Record<PaymentStatus, string> = {
  [PaymentStatus.PAID]: 'Pago',
  [PaymentStatus.PARTIALLY_PAID]: 'Parcialmente Pago',
  [PaymentStatus.PENDING]: 'Pendente',
  [PaymentStatus.CANCELED]: 'Cancelado',
  [PaymentStatus.COMPLETED]: 'Vencido',
  [PaymentStatus.REFUNDED]: 'Estornado',
};

export const PAYMENT_STATUS_CLASSES: Record<PaymentStatus, string> = {
  [PaymentStatus.PAID]: 'status-paid',
  [PaymentStatus.PARTIALLY_PAID]: 'status-partially-paid',
  [PaymentStatus.PENDING]: 'status-pending',
  [PaymentStatus.CANCELED]: 'status-canceled',
  [PaymentStatus.COMPLETED]: 'status-completed',
  [PaymentStatus.REFUNDED]: 'status-refunded',
};
