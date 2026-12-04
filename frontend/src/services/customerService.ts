import api from "./api";
import type { Customer, CustomerPayload } from "../types/customer.types";
import type { ApiResponse } from "../types/auth.types";

export const customerService = {
  async getAll(): Promise<Customer[]> {
    const { data } = await api.get<ApiResponse<Customer[]>>("/customers");
    return data.data;
  },
  async create(payload: CustomerPayload): Promise<Customer> {
    const { data } = await api.post<ApiResponse<Customer>>(
      "/customers",
      payload,
    );
    return data.data;
  },
  async update(id: string, payload: CustomerPayload): Promise<Customer> {
    const { data } = await api.put<ApiResponse<Customer>>(
      `/customers/${id}`,
      payload,
    );
    return data.data;
  },
  async delete(id: string): Promise<void> {
    await api.delete(`/customers/${id}`);
  },
};
