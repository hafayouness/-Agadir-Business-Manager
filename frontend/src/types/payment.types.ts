export type SettlementMethod = "CASH" | "CARD" | "BANK_TRANSFER" | "CHECK";

export type PaymentPartyType = "customers" | "suppliers";

export interface PaymentRequest {
  requestId: string;
  amount: string;
  paymentMethod: SettlementMethod;
  reference?: string;
  note?: string;
}

export interface Payment {
  id: string;
  requestId: string;
  partyId: string;
  partyName: string;
  amount: number;
  debtBefore: number;
  debtAfter: number;
  paymentMethod: SettlementMethod;
  reference: string | null;
  note: string | null;
  createdAt: string;
}

export interface PaymentPage {
  content: Payment[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export const PAYMENT_METHOD_LABELS: Record<SettlementMethod, string> = {
  CASH: "Espèces",
  CARD: "Carte bancaire",
  BANK_TRANSFER: "Virement bancaire",
  CHECK: "Chèque",
};
