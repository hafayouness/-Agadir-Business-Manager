import api from "./api";

import type {
  ChartData,
  DashboardStats,
  FinancialDashboard,
} from "../types/dashboard.types";

import type { ApiResponse } from "../types/auth.types";

export const dashboardService = {
  async getStats(): Promise<DashboardStats> {
    const { data } =
      await api.get<ApiResponse<DashboardStats>>("/dashboard/stats");

    return data.data;
  },

  async getChart(): Promise<ChartData[]> {
    const { data } =
      await api.get<ApiResponse<ChartData[]>>("/dashboard/chart");

    return data.data;
  },

  async getFinancial(): Promise<FinancialDashboard> {
    const { data } = await api.get<ApiResponse<FinancialDashboard>>(
      "/dashboard/financial",
    );

    return data.data;
  },
};
