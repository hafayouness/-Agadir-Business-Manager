import api from "./api";
import type { ApiResponse } from "../types/auth.types";
import type { Category, CategoryRequest } from "../types/category.types";

export const categoryService = {
  async getAll(): Promise<Category[]> {
    const { data } = await api.get<ApiResponse<Category[]>>("/categories");

    return data.data;
  },

  async getById(id: string): Promise<Category> {
    const { data } = await api.get<ApiResponse<Category>>(`/categories/${id}`);

    return data.data;
  },

  async create(payload: CategoryRequest): Promise<Category> {
    const { data } = await api.post<ApiResponse<Category>>(
      "/categories",
      payload,
    );

    return data.data;
  },

  async update(id: string, payload: CategoryRequest): Promise<Category> {
    const { data } = await api.put<ApiResponse<Category>>(
      `/categories/${id}`,
      payload,
    );

    return data.data;
  },

  async delete(id: string): Promise<void> {
    await api.delete(`/categories/${id}`);
  },
};
