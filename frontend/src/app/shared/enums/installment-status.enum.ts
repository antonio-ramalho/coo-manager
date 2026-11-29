export enum InstallmentStatus {
  PENDING = 'PENDING',
  PAID = 'PAID',
  OVERDUE = 'OVERDUE',
  CANCELED = 'CANCELED',
}

export const INSTALLMENT_STATUS_LABELS: Record<InstallmentStatus, string> = {
  [InstallmentStatus.PENDING]: 'Pendente',
  [InstallmentStatus.PAID]: 'Paga',
  [InstallmentStatus.OVERDUE]: 'Vencida',
  [InstallmentStatus.CANCELED]: 'Cancelada',
};

export const INSTALLMENT_STATUS_CLASSES: Record<InstallmentStatus, string> = {
  [InstallmentStatus.PENDING]: 'status-pending',
  [InstallmentStatus.PAID]: 'status-paid',
  [InstallmentStatus.OVERDUE]: 'status-overdue',
  [InstallmentStatus.CANCELED]: 'status-canceled',
};
