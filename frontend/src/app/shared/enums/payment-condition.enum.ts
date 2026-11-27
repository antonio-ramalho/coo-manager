export enum PaymentCondition {
  IN_CASH = 'IN_CASH',
  INSTALLMENT = 'INSTALLMENT',
}

export const PAYMENT_CONDITION_LABELS: Record<PaymentCondition, string> = {
  [PaymentCondition.IN_CASH]: 'À Vista',
  [PaymentCondition.INSTALLMENT]: 'A Prazo / Parcelado',
};
