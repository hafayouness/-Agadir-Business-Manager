import api from "./api";
import type { CreatePurchasePayload, Purchase } from "../types/purchase.types";
import type { ApiResponse } from "../types/auth.types";

export const purchaseService = {
  async getAll(): Promise<Purchase[]> {
    const { data } = await api.get<ApiResponse<Purchase[]>>("/purchases");
    return data.data;
  },
  async create(payload: CreatePurchasePayload): Promise<Purchase> {
    const { data } = await api.post<ApiResponse<Purchase>>(
      "/purchases",
      payload,
    );
    return data.data;
  },
};
