import { useQuery } from "@tanstack/react-query";
import { BellRing, AlertTriangle, CircleAlert } from "lucide-react";
import { Link } from "react-router-dom";

import { Card } from "../ui/Card";
import { Badge } from "../ui/Badge";
import { stockService } from "../../services/stockService";
import { useAuthStore } from "../../stores/auth.store";
import { canManageStock } from "../../utils/stock";

interface Props {
  showLink?: boolean;
}

export function StockAlerts({ showLink = false }: Props) {
  const user = useAuthStore((state) => state.user);

  const authorized = !!user && canManageStock(user.role);

  const {
    data: alerts = [],
    isLoading,
    isError,
  } = useQuery({
    queryKey: ["stock-alerts", user?.tenantId, user?.id],

    queryFn: stockService.getAlerts,

    enabled: authorized,

    refetchInterval: 30_000,
    refetchOnWindowFocus: true,
  });

  if (!authorized || isLoading) return null;

  if (isError) {
    return (
      <Card className="p-4 text-sm text-red-500">
        Impossible de charger les alertes de stock.
      </Card>
    );
  }

  if (alerts.length === 0) return null;

  const sortedAlerts = [...alerts].sort(
    (a, b) => a.currentStock - b.currentStock,
  );

  return (
    <Card className="space-y-4 p-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2">
          <BellRing className="h-5 w-5 text-amber-500" />

          <h2 className="text-lg font-bold">Alertes de stock</h2>

          <Badge tone="danger">{alerts.length}</Badge>
        </div>

        {showLink && (
          <Link to="/inventory" className="text-sm font-medium text-brand-600">
            Gérer le stock
          </Link>
        )}
      </div>

      {sortedAlerts.map((product) => {
        const isEmpty = product.currentStock === 0;

        const isCritical =
          product.currentStock > 0 &&
          product.currentStock <= product.minimumStock / 2;

        return (
          <div
            key={product.productId}
            className={`flex items-start gap-3 rounded-xl border p-4 ${
              isEmpty
                ? "border-red-200 bg-red-50 dark:border-red-900 dark:bg-red-950/30"
                : "border-amber-200 bg-amber-50 dark:border-amber-900 dark:bg-amber-950/30"
            }`}
          >
            {isEmpty ? (
              <CircleAlert className="h-6 w-6 shrink-0 text-red-500" />
            ) : (
              <AlertTriangle className="h-6 w-6 shrink-0 text-amber-500" />
            )}

            <div className="flex-1">
              <p className="font-semibold">{product.productName}</p>

              <p
                className={`text-sm ${
                  isEmpty
                    ? "text-red-600 dark:text-red-400"
                    : "text-amber-600 dark:text-amber-400"
                }`}
              >
                {isEmpty
                  ? "Produit épuisé. Réapprovisionnement nécessaire."
                  : isCritical
                    ? "Attention ! Rupture imminente."
                    : "Stock faible. Prévoir une commande."}
              </p>

              <p className="mt-1 text-xs text-slate-500">
                Stock actuel : {product.currentStock}
                {" | "}
                Minimum : {product.minimumStock}
              </p>
            </div>

            <Badge tone={isEmpty ? "danger" : "warning"}>
              {isEmpty ? "Épuisé" : isCritical ? "Critique" : "Faible"}
            </Badge>
          </div>
        );
      })}
    </Card>
  );
}
