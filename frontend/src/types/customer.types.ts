export interface Customer {
  id: string;
  fullName: string;
  phone: string | null;
  email: string | null;
  address: string | null;
  totalDebt: number;
}

export interface CustomerPayload {
  fullName: string;
  phone?: string;
  email?: string;
  address?: string;
  initialDebt?: number;
}
