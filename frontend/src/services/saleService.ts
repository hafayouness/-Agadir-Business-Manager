import api from "./api";
import type { CreateSalePayload, SaleResponse } from "../types/sale.types";
import type { ApiResponse } from "../types/auth.types";

export const saleService = {
  async create(payload: CreateSalePayload): Promise<SaleResponse> {
    const { data } = await api.post<ApiResponse<SaleResponse>>(
      "/sales",
      payload,
    );
    return data.data;
  },
};
