import api from "./api";
import type { ApiResponse } from "../types/auth.types";
import type { Tenant, TenantPayload } from "../types/tenant.service";

export const tenantService = {
  async getCurrent(): Promise<Tenant> {
    const { data } = await api.get<ApiResponse<Tenant>>("/tenant");
    return data.data;
  },

  async update(payload: TenantPayload): Promise<Tenant> {
    const { data } = await api.put<ApiResponse<Tenant>>("/tenant", payload);
    return data.data;
  },
  async uploadLogo(file: File): Promise<Tenant> {
    const formData = new FormData();
    formData.append("file", file);
    const { data } = await api.post<ApiResponse<Tenant>>(
      "/tenant/logo",
      formData,
      {
        headers: { "Content-Type": "multipart/form-data" },
      },
    );
    return data.data;
  },
};
