export type PaymentMethod = "CASH" | "CARD" | "CREDIT";

export interface CartItem {
  productId: string;
  name: string;
  price: number;
  quantity: number;
  stock: number;
}

export interface CreateSalePayload {
  customerId?: string;
  items: { productId: string; quantity: number }[];
  paymentMethod: PaymentMethod;
  paidAmount: number;
}

export interface SaleResponse {
  id: string;
  invoiceNumber: string;
  totalAmount: number;
  paidAmount: number;
  changeAmount: number;
  paymentMethod: PaymentMethod;
  createdAt: string;
  customerName?: string | null;
  items: {
    productId: string;
    name: string;
    price: number;
    quantity: number;
    productName: string;
    unitPrice: number;
    totalPrice: number;
  }[];
}
