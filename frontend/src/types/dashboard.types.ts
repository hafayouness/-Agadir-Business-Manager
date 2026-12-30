export interface DashboardStats {
  todaySales: number;
  totalRevenue: number;
  totalPurchases: number;
  totalProducts: number;
  lowStockProducts: number;
  totalCustomers: number;
}

export interface ChartData {
  label: string;
  value: number;
}

export interface FinancialDashboard {
  totalCustomerDebt: number;
  totalSupplierDebt: number;
  customerPaymentsThisMonth: number;
  supplierPaymentsThisMonth: number;
  month: string;
}
