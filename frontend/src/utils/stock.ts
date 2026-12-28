import type { QueryClient } from "@tanstack/react-query";
import type { Role } from "../types/auth.types";

export function canManageStock(role?: Role): boolean {
  return (
    role === "BUSINESS_OWNER" || role === "MANAGER" || role === "STOCK_MANAGER"
  );
}

export async function invalidateStockQueries(queryClient: QueryClient) {
  await Promise.all([
    queryClient.invalidateQueries({
      queryKey: ["products"],
    }),
    queryClient.invalidateQueries({
      queryKey: ["stock-movements"],
    }),
    queryClient.invalidateQueries({
      queryKey: ["stock-alerts"],
    }),
    queryClient.invalidateQueries({
      queryKey: ["dashboard-stats"],
    }),
    queryClient.invalidateQueries({
      queryKey: ["report-stock-value"],
    }),
  ]);
}
