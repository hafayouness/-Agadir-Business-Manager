export interface PurchaseItem {
  productId: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Purchase {
  id: string;
  referenceNumber: string;
  supplierId: string;
  supplierName: string;
  totalAmount: number;
  paidAmount: number;
  remainingDebt: number;
  createdAt: string;
  items: PurchaseItem[];
}

export interface CreatePurchasePayload {
  supplierId: string;
  items: { productId: string; quantity: number; unitPrice: number }[];
  paidAmount: number;
  referenceNumber?: string;
}
