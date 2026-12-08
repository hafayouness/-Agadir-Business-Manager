import api from "./api";
import type { CreateProductPayload, Product } from "../types/product.types";
import type { ApiResponse } from "../types/auth.types";

export const productService = {
  async getAll(): Promise<Product[]> {
    const { data } = await api.get<ApiResponse<Product[]>>("/products");
    return data.data;
  },
  async create(payload: CreateProductPayload): Promise<Product> {
    const { data } = await api.post<ApiResponse<Product>>("/products", payload);
    return data.data;
  },
  async update(id: string, payload: CreateProductPayload): Promise<Product> {
    const { data } = await api.put<ApiResponse<Product>>(
      `/products/${id}`,
      payload,
    );
    return data.data;
  },
  async delete(id: string): Promise<void> {
    await api.delete(`/products/${id}`);
  },
};
