export interface Tenant {
  id: string;
  name: string;
  slug: string;
  address: string | null;
  phone: string | null;
  email: string | null;
  ice: string | null;
  rc: string | null;
  patente: string | null;
  logoUrl: string | null;
}

export interface TenantPayload {
  name: string;
  address?: string;
  phone?: string;
  email?: string;
  ice?: string;
  rc?: string;
  patente?: string;
  logoUrl?: string;
}
