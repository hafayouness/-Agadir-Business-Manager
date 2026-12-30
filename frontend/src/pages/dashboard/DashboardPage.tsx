import { useQuery } from "@tanstack/react-query";
import {
  ArrowUpRight,
  Package,
  ShoppingCart,
  TrendingUp,
  Users,
  Wallet,
} from "lucide-react";
import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";

import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";

import { formatCurrency } from "../../utils/format";
import { useAuthStore } from "../../stores/auth.store";
import { dashboardService } from "../../services/dashboardService";

import { StockAlerts } from "../../components/stock/StockAlerts";
import { FinancialOverview } from "./FinancialOverview";

export function DashboardPage() {
  const { user } = useAuthStore();

  const { data: stats, isLoading: loadingStats } = useQuery({
    queryKey: ["dashboard-stats"],
    queryFn: dashboardService.getStats,
  });

  const { data: chartData, isLoading: loadingChart } = useQuery({
    queryKey: ["dashboard-chart"],
    queryFn: dashboardService.getChart,
  });

  if (loadingStats || loadingChart) return <Spinner />;

  const salesPurchaseDifference =
    (stats?.totalRevenue || 0) - (stats?.totalPurchases || 0);

  return (
    <div className="space-y-6">
      {/* ================= EN-TÊTE ================= */}

      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white text-center mb-1">
          Bonjour, {user?.firstName}
        </h1>

        <p className="text-sm text-slate-500 text-center">
          Voici l'aperçu de{" "}
          <span className="font-medium">{user?.tenantName}</span> aujourd'hui.
        </p>
      </div>

      {/* ================= ALERTES DE STOCK ABM-20 ================= */}

      <StockAlerts showLink />

      {/* ================= CARTES KPI ================= */}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {/* VENTES DU JOUR */}

        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm font-medium text-slate-500">
                Ventes du jour
              </p>

              <p className="mt-2 text-2xl font-bold text-slate-900 dark:text-white">
                {formatCurrency(stats?.todaySales || 0)}
              </p>
            </div>

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
              <ShoppingCart className="h-5 w-5" />
            </div>
          </div>

          <div className="mt-4 flex items-center gap-1.5">
            <span className="flex items-center gap-0.5 text-xs font-semibold text-emerald-600">
              <ArrowUpRight className="h-3.5 w-3.5" />
              Aujourd'hui
            </span>
          </div>
        </Card>

        {/* CHIFFRE D'AFFAIRES */}

        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm font-medium text-slate-500">
                Chiffre d'affaires
              </p>

              <p className="mt-2 text-2xl font-bold text-slate-900 dark:text-white">
                {formatCurrency(stats?.totalRevenue || 0)}
              </p>
            </div>

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
              <TrendingUp className="h-5 w-5" />
            </div>
          </div>

          <div className="mt-4 flex items-center gap-1.5">
            <span className="flex items-center gap-0.5 text-xs font-semibold text-emerald-600">
              <ArrowUpRight className="h-3.5 w-3.5" />
              Total
            </span>
          </div>
        </Card>

        {/* ÉCART VENTES / ACHATS */}

        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm font-medium text-slate-500">
                Écart ventes / achats
              </p>

              <p
                className={`mt-2 text-2xl font-bold ${
                  salesPurchaseDifference >= 0
                    ? "text-emerald-600"
                    : "text-red-600"
                }`}
              >
                {formatCurrency(salesPurchaseDifference)}
              </p>
            </div>

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-50 text-purple-600">
              <Wallet className="h-5 w-5" />
            </div>
          </div>

          <div className="mt-4 flex items-center gap-1.5">
            <span className="text-xs text-slate-400">CA - Achats</span>
          </div>
        </Card>

        {/* ALERTE STOCK */}

        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm font-medium text-slate-500">Alerte Stock</p>

              <p className="mt-2 text-2xl font-bold text-slate-900 dark:text-white">
                {stats?.lowStockProducts || 0}
              </p>
            </div>

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-red-50 text-red-600">
              <Package className="h-5 w-5" />
            </div>
          </div>

          <div className="mt-4 flex items-center gap-1.5">
            <span className="text-xs font-semibold text-red-600">
              Produits au seuil d'alerte ou en dessous
            </span>
          </div>
        </Card>
      </div>

      {/* ================= DASHBOARD FINANCIER ABM-21 ================= */}

      <FinancialOverview />

      {/* ================= GRAPHIQUE DES VENTES ================= */}

      <Card className="p-6">
        <div className="mb-4 flex items-center justify-between">
          <div>
            <h2 className="text-lg font-semibold text-slate-900 dark:text-white">
              Ventes des 7 derniers jours
            </h2>

            <p className="text-sm text-slate-500">
              Évolution de votre chiffre d'affaires
            </p>
          </div>

          <Badge tone="info">MAD</Badge>
        </div>

        <div className="h-80 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart
              data={chartData}
              margin={{ left: -10, right: 10, top: 10 }}
            >
              <defs>
                <linearGradient id="sales" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#3b82f6" stopOpacity={0.35} />

                  <stop offset="100%" stopColor="#3b82f6" stopOpacity={0} />
                </linearGradient>
              </defs>

              <CartesianGrid
                strokeDasharray="3 3"
                stroke="#e2e8f0"
                vertical={false}
              />

              <XAxis
                dataKey="label"
                tickLine={false}
                axisLine={false}
                tick={{
                  fill: "#94a3b8",
                  fontSize: 12,
                }}
              />

              <YAxis
                tickLine={false}
                axisLine={false}
                tick={{
                  fill: "#94a3b8",
                  fontSize: 12,
                }}
              />

              <Tooltip
                formatter={(v) => [formatCurrency(Number(v ?? 0)), "Ventes"]}
                contentStyle={{
                  borderRadius: 12,
                  border: "1px solid #e2e8f0",
                  fontSize: 12,
                }}
              />

              <Area
                type="monotone"
                dataKey="value"
                stroke="#3b82f6"
                strokeWidth={2.5}
                fill="url(#sales)"
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </Card>

      {/* ================= RÉSUMÉ RAPIDE ================= */}

      <div className="grid gap-4 sm:grid-cols-3">
        {/* PRODUITS */}

        <Card className="p-5 flex items-center gap-4">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
            <Package className="h-6 w-6" />
          </div>

          <div>
            <p className="text-xs text-slate-500">Produits en catalogue</p>

            <p className="text-xl font-bold text-slate-900 dark:text-white">
              {stats?.totalProducts || 0}
            </p>
          </div>
        </Card>

        {/* CLIENTS */}

        <Card className="p-5 flex items-center gap-4">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
            <Users className="h-6 w-6" />
          </div>

          <div>
            <p className="text-xs text-slate-500">Clients enregistrés</p>

            <p className="text-xl font-bold text-slate-900 dark:text-white">
              {stats?.totalCustomers || 0}
            </p>
          </div>
        </Card>

        {/* ACHATS */}

        <Card className="p-5 flex items-center gap-4">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-orange-50 text-orange-600">
            <ShoppingCart className="h-6 w-6" />
          </div>

          <div>
            <p className="text-xs text-slate-500">Total Achats</p>

            <p className="text-xl font-bold text-slate-900 dark:text-white">
              {formatCurrency(stats?.totalPurchases || 0)}
            </p>
          </div>
        </Card>
      </div>
    </div>
  );
}
