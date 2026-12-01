export interface Product {
  id: string;
  name: string;
  sku: string | null;
  barcode: string | null;
  sellingPrice: number;
  purchasePrice: number;
  currentStock: number;
  minimumStock: number;
  categoryId: string | null;
  categoryName: string | null;
  active: boolean;
}

export interface CreateProductPayload {
  name: string;
  sku?: string;
  barcode?: string;
  sellingPrice: number;
  purchasePrice: number;
  currentStock: number;
  minimumStock: number;
  categoryId?: string;
}
