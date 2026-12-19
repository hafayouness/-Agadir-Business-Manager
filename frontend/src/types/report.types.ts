export interface TopProduct {
  productId: string;
  productName: string;
  totalQuantitySold: number;
  totalRevenue: number;
  totalProfit: number;
}

export interface StockValue {
  totalPurchaseValue: number;
  totalSellingValue: number;
  totalProducts: number;
  totalQuantity: number;
}
