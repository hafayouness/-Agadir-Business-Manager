import api from "./api";
import type { ApiResponse } from "../types/auth.types";

import type {
  StockMovement,
  StockMovementPage,
  StockAdjustmentRequest,
  StockAlert,
} from "../types/stock.types";

export const stockService = {
  async getMovements(
    productId?: string,
    page = 0,
    size = 20,
  ): Promise<StockMovementPage> {
    const { data } = await api.get<ApiResponse<StockMovementPage>>(
      "/stock/movements",
      {
        params: { productId, page, size },
      },
    );

    return data.data;
  },

  async adjustStock(payload: StockAdjustmentRequest): Promise<StockMovement> {
    const { data } = await api.post<ApiResponse<StockMovement>>(
      "/stock/adjustments",
      payload,
    );

    return data.data;
  },

  async getAlerts(): Promise<StockAlert[]> {
    const { data } = await api.get<ApiResponse<StockAlert[]>>("/stock/alerts");

    return data.data;
  },
};
