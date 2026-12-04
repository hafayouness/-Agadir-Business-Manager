export interface Supplier {
  id: string;
  companyName: string;
  contactName: string | null;
  phone: string | null;
  email: string | null;
  address: string | null;
  totalDebt: number;
}

export interface SupplierPayload {
  companyName: string;
  contactName?: string;
  phone?: string;
  email?: string;
  address?: string;
  initialDebt?: number;
}
