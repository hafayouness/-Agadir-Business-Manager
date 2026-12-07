import api from "./api";
import type { Supplier, SupplierPayload } from "../types/supplier.types";
import type { ApiResponse } from "../types/auth.types";

export const supplierService = {
  async getAll(): Promise<Supplier[]> {
    const { data } = await api.get<ApiResponse<Supplier[]>>("/Suppliers");
    return data.data;
  },
  async create(payload: SupplierPayload): Promise<Supplier> {
    const { data } = await api.post<ApiResponse<Supplier>>(
      "/Suppliers",
      payload,
    );
    return data.data;
  },
  async update(id: string, payload: SupplierPayload): Promise<Supplier> {
    const { data } = await api.put<ApiResponse<Supplier>>(
      `/Suppliers/${id}`,
      payload,
    );
    return data.data;
  },
  async delete(id: string): Promise<void> {
    await api.delete(`/suppliers/${id}`);
  },
};
