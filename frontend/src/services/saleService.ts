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
  async getAll(): Promise<SaleResponse[]> {
    const { data } = await api.get<ApiResponse<SaleResponse[]>>("/sales");
    return data.data;
  },
  async getById(id: string): Promise<SaleResponse> {
    const { data } = await api.get<ApiResponse<SaleResponse>>(`/sales/${id}`);
    return data.data;
  },
  async downloadInvoice(saleId: string): Promise<Blob> {
    const response = await api.get(`/sales/${saleId}/invoice`, {
      responseType: "blob",
    });
    return response.data;
  },
};
