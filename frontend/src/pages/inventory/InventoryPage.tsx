import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Package,
  AlertTriangle,
  Warehouse,
  Search,
  Pencil,
  RefreshCw,
} from "lucide-react";

import { Card } from "../../components/ui/Card";
import { Button } from "../../components/ui/Button";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";

import { productService } from "../../services/productService";
import { stockService } from "../../services/stockService";
import { useAuthStore } from "../../stores/auth.store";
import { canManageStock } from "../../utils/stock";
import { StockAlerts } from "../../components/stock/StockAlerts";

import type { Product } from "../../types/product.types";
import type { MovementType } from "../../types/stock.types";

import { StockAdjustmentModal } from "./StockAdjustmentModal";

const movementLabels: Record<MovementType, string> = {
  INITIAL: "Stock initial",
  PURCHASE: "Achat",
  SALE: "Vente",
  ADJUSTMENT: "Ajustement",
  RETURN: "Retour",
};

const movementTones = {
  INITIAL: "info",
  PURCHASE: "success",
  SALE: "danger",
  ADJUSTMENT: "warning",
  RETURN: "neutral",
} as const;

export function InventoryPage() {
  const user = useAuthStore((state) => state.user);

  if (!user || !canManageStock(user.role)) {
    return (
      <Card className="p-8 text-center">
        Vous n'êtes pas autorisé à gérer le stock.
      </Card>
    );
  }

  return (
    <InventoryContent
      key={`${user.tenantId}:${user.id}`}
      tenantId={user.tenantId}
      userId={user.id}
    />
  );
}

interface InventoryContentProps {
  tenantId: string;
  userId: string;
}

function InventoryContent({ tenantId, userId }: InventoryContentProps) {
  const [search, setSearch] = useState("");
  const [productId, setProductId] = useState("");
  const [page, setPage] = useState(0);

  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);

  const productsQuery = useQuery({
    queryKey: ["products", "inventory", tenantId, userId],
    queryFn: productService.getAll,
  });

  const alertsQuery = useQuery({
    queryKey: ["stock-alerts", tenantId, userId],
    queryFn: stockService.getAlerts,
  });

  const movementsQuery = useQuery({
    queryKey: ["stock-movements", tenantId, userId, productId, page],
    queryFn: () => stockService.getMovements(productId || undefined, page, 20),
  });

  const products = (productsQuery.data ?? []).filter(
    (product) => product.active,
  );

  const alerts = alertsQuery.data ?? [];

  const movements = movementsQuery.data;

  const outOfStock = products.filter(
    (product) => product.currentStock === 0,
  ).length;

  const filteredProducts = products.filter((product) => {
    const term = search.toLowerCase().trim();

    return (
      product.name.toLowerCase().includes(term) ||
      (product.categoryName ?? "").toLowerCase().includes(term)
    );
  });

  const refresh = () => {
    void productsQuery.refetch();
    void alertsQuery.refetch();
    void movementsQuery.refetch();
  };

  if (productsQuery.isLoading || alertsQuery.isLoading) {
    return <Spinner />;
  }

  if (productsQuery.isError || alertsQuery.isError) {
    return (
      <Card className="space-y-4 p-6">
        <p className="text-red-500">
          Impossible de charger les informations du stock.
        </p>

        <Button onClick={refresh}>Réessayer</Button>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">Gestion du stock</h1>

          <p className="text-sm text-slate-500">
            Consultez votre inventaire et vos mouvements.
          </p>
        </div>

        <Button
          variant="outline"
          onClick={refresh}
          loading={
            productsQuery.isFetching ||
            alertsQuery.isFetching ||
            movementsQuery.isFetching
          }
        >
          <RefreshCw className="h-4 w-4" />
          Actualiser
        </Button>
      </div>

      <div className="grid gap-4 sm:grid-cols-3">
        <Card className="p-5">
          <Package className="mb-3 h-6 w-6 text-blue-500" />

          <p className="text-sm text-slate-500">Produits actifs</p>

          <p className="text-3xl font-bold">{products.length}</p>
        </Card>

        <Card className="p-5">
          <AlertTriangle className="mb-3 h-6 w-6 text-amber-500" />

          <p className="text-sm text-slate-500">Produits en alerte</p>

          <p className="text-3xl font-bold text-amber-500">{alerts.length}</p>
        </Card>

        <Card className="p-5">
          <Warehouse className="mb-3 h-6 w-6 text-red-500" />

          <p className="text-sm text-slate-500">Ruptures de stock</p>

          <p className="text-3xl font-bold text-red-500">{outOfStock}</p>
        </Card>
      </div>

      <StockAlerts />

      <Card className="space-y-5 p-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-lg font-semibold">Inventaire actuel</h2>

          <div className="relative">
            <Search className="absolute left-3 top-3 h-4 w-4 text-slate-400" />

            <input
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Rechercher un produit..."
              aria-label="Rechercher un produit"
              className="h-10 rounded-lg border border-slate-200 pl-9 pr-3 text-sm dark:border-slate-700 dark:bg-slate-900"
            />
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500 dark:bg-slate-800">
              <tr>
                <th className="p-3">Produit</th>
                <th className="p-3">Catégorie</th>
                <th className="p-3">Stock actuel</th>
                <th className="p-3">Stock minimum</th>
                <th className="p-3">Statut</th>
                <th className="p-3">Action</th>
              </tr>
            </thead>

            <tbody>
              {filteredProducts.map((product) => (
                <tr
                  key={product.id}
                  className="border-b border-slate-100 dark:border-slate-800"
                >
                  <td className="p-3 font-medium">{product.name}</td>

                  <td className="p-3">
                    {product.categoryName || "Sans catégorie"}
                  </td>

                  <td className="p-3 font-bold">{product.currentStock}</td>

                  <td className="p-3">{product.minimumStock}</td>

                  <td className="p-3">
                    <Badge
                      tone={
                        product.currentStock === 0
                          ? "danger"
                          : product.currentStock <= product.minimumStock
                            ? "warning"
                            : "success"
                      }
                    >
                      {product.currentStock === 0
                        ? "Rupture"
                        : product.currentStock <= product.minimumStock
                          ? "Stock faible"
                          : "Disponible"}
                    </Badge>
                  </td>

                  <td className="p-3">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setSelectedProduct(product)}
                    >
                      <Pencil className="h-4 w-4" />
                      Ajuster
                    </Button>
                  </td>
                </tr>
              ))}

              {filteredProducts.length === 0 && (
                <tr>
                  <td colSpan={6} className="p-8 text-center text-slate-500">
                    Aucun produit trouvé.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      {/* Historique du stock */}

      <Card className="space-y-5 p-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="text-lg font-semibold">Historique des mouvements</h2>

          <select
            value={productId}
            aria-label="Filtrer les mouvements par produit"
            onChange={(e) => {
              setProductId(e.target.value);
              setPage(0);
            }}
            className="rounded-lg border border-slate-200 p-2 text-sm dark:border-slate-700 dark:bg-slate-900"
          >
            <option value="">Tous les produits</option>

            {(productsQuery.data ?? []).map((product) => (
              <option key={product.id} value={product.id}>
                {product.name}
              </option>
            ))}
          </select>
        </div>

        {movementsQuery.isLoading ? (
          <Spinner />
        ) : movementsQuery.isError ? (
          <p className="text-red-500">Impossible de charger les mouvements.</p>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase text-slate-500 dark:bg-slate-800">
                  <tr>
                    <th className="p-3">Date</th>
                    <th className="p-3">Produit</th>
                    <th className="p-3">Type</th>
                    <th className="p-3">Quantité</th>
                    <th className="p-3">Avant</th>
                    <th className="p-3">Après</th>
                    <th className="p-3">Motif</th>
                  </tr>
                </thead>

                <tbody>
                  {movements?.content.map((movement) => (
                    <tr
                      key={movement.id}
                      className="border-b border-slate-100 dark:border-slate-800"
                    >
                      <td className="whitespace-nowrap p-3">
                        {new Date(movement.createdAt).toLocaleString("fr-MA")}
                      </td>

                      <td className="p-3 font-medium">
                        {movement.productName}
                      </td>

                      <td className="p-3">
                        <Badge tone={movementTones[movement.type]}>
                          {movementLabels[movement.type]}
                        </Badge>
                      </td>

                      <td
                        className={`p-3 font-bold ${
                          movement.quantity > 0
                            ? "text-emerald-500"
                            : "text-red-500"
                        }`}
                      >
                        {movement.quantity > 0 ? "+" : ""}
                        {movement.quantity}
                      </td>

                      <td className="p-3">{movement.stockBefore ?? "—"}</td>

                      <td className="p-3">{movement.stockAfter ?? "—"}</td>

                      <td className="p-3">{movement.reason || "—"}</td>
                    </tr>
                  ))}

                  {movements?.content.length === 0 && (
                    <tr>
                      <td
                        colSpan={7}
                        className="p-8 text-center text-slate-500"
                      >
                        Aucun mouvement enregistré.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}

            <div className="flex items-center justify-between">
              <Button
                variant="outline"
                size="sm"
                disabled={page === 0 || movementsQuery.isFetching}
                onClick={() => setPage((previous) => previous - 1)}
              >
                Précédent
              </Button>

              <span className="text-sm text-slate-500">
                Page {page + 1} / {Math.max(1, movements?.totalPages ?? 1)}
              </span>

              <Button
                variant="outline"
                size="sm"
                disabled={
                  !movements ||
                  page + 1 >= movements.totalPages ||
                  movementsQuery.isFetching
                }
                onClick={() => setPage((previous) => previous + 1)}
              >
                Suivant
              </Button>
            </div>
          </>
        )}
      </Card>

      {selectedProduct && (
        <StockAdjustmentModal
          key={selectedProduct.id}
          product={selectedProduct}
          onClose={() => setSelectedProduct(null)}
        />
      )}
    </div>
  );
}
