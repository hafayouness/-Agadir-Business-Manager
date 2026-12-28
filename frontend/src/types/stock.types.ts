export type MovementType =
  | "INITIAL"
  | "PURCHASE"
  | "SALE"
  | "ADJUSTMENT"
  | "RETURN";

export interface StockMovement {
  id: string;
  productId: string;
  productName: string;
  type: MovementType;
  quantity: number;
  stockBefore: number | null;
  stockAfter: number | null;
  reason: string | null;
  createdAt: string;
}

export interface StockMovementPage {
  content: StockMovement[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface StockAdjustmentRequest {
  productId: string;
  expectedStock: number;
  countedStock: number;
  reason: string;
}

export interface StockAlert {
  productId: string;
  productName: string;
  currentStock: number;
  minimumStock: number;
}
