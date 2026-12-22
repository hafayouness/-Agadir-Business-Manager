import { useQuery } from "@tanstack/react-query";
import { categoryService } from "../services/categoryService";
import { useAuthStore } from "../stores/auth.store";

export function useCategories() {
  const user = useAuthStore((state) => state.user);

  return useQuery({
    queryKey: ["categories", user?.email],
    queryFn: categoryService.getAll,
    enabled: !!user,
  });
}
