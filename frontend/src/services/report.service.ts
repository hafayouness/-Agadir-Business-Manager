import api from "./api";
import type { StockValue, TopProduct } from "../types/report.types";

interface ApiResponse<T> {
  success: boolean;
  data: T;
}

export const reportService = {
  async getTopProducts(): Promise<TopProduct[]> {
    const { data } = await api.get<ApiResponse<TopProduct[]>>(
      "/reports/top-products",
    );
    return data.data;
  },
  async getStockValue(): Promise<StockValue> {
    const { data } = await api.get<ApiResponse<StockValue>>(
      "/reports/stock-value",
    );
    return data.data;
  },
  async exportProducts(): Promise<void> {
    const response = await api.get("/reports/export/products", {
      responseType: "blob",
    });
    const blob = new Blob([response.data], {
      type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `produits_${new Date().toISOString().slice(0, 10)}.xlsx`;
    link.click();
    window.URL.revokeObjectURL(url);
  },
};
