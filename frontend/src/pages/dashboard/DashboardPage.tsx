import {
  ArrowDownRight,
  ArrowUpRight,
  Package,
  ShoppingCart,
  TrendingUp,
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
import { formatCurrency } from "../../utils/format";
import { useAuthStore } from "../../stores/auth.store";

const kpis = [
  {
    label: "Ventes du jour",
    value: 12450,
    delta: +12.4,
    icon: ShoppingCart,
    tone: "success" as const,
  },
  {
    label: "Chiffre d'affaires",
    value: 87320,
    delta: +8.1,
    icon: TrendingUp,
    tone: "info" as const,
  },
  {
    label: "Achats du mois",
    value: 45120,
    delta: -3.2,
    icon: Wallet,
    tone: "warning" as const,
  },
  {
    label: "Produits en stock",
    value: 1248,
    delta: +2.0,
    icon: Package,
    tone: "neutral" as const,
  },
];

const chartData = [
  { day: "Lun", ventes: 4200 },
  { day: "Mar", ventes: 5800 },
  { day: "Mer", ventes: 4900 },
  { day: "Jeu", ventes: 7200 },
  { day: "Ven", ventes: 9100 },
  { day: "Sam", ventes: 11200 },
  { day: "Dim", ventes: 6700 },
];

export function DashboardPage() {
  const { user } = useAuthStore();

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          Bonjour, {user?.firstName} 👋
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Voici l'aperçu de{" "}
          <span className="font-medium">{user?.tenantName}</span> aujourd'hui.
        </p>
      </div>

      {/* KPI cards */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {kpis.map(({ label, value, delta, icon: Icon, tone }) => (
          <Card key={label} className="p-5">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-sm font-medium text-slate-500 dark:text-slate-400">
                  {label}
                </p>
                <p className="mt-2 text-2xl font-bold text-slate-900 dark:text-white">
                  {label.includes("Produits") ? value : formatCurrency(value)}
                </p>
              </div>
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-600 dark:bg-brand-900/30 dark:text-brand-300">
                <Icon className="h-5 w-5" />
              </div>
            </div>
            <div className="mt-4 flex items-center gap-1.5">
              <span
                className={
                  delta >= 0
                    ? "flex items-center gap-0.5 text-xs font-semibold text-emerald-600"
                    : "flex items-center gap-0.5 text-xs font-semibold text-red-600"
                }
              >
                {delta >= 0 ? (
                  <ArrowUpRight className="h-3.5 w-3.5" />
                ) : (
                  <ArrowDownRight className="h-3.5 w-3.5" />
                )}
                {Math.abs(delta)}%
              </span>
              <span className="text-xs text-slate-400">vs hier</span>
              <Badge tone={tone} className="ml-auto">
                Phase 1
              </Badge>
            </div>
          </Card>
        ))}
      </div>

      {/* Chart */}
      <Card className="p-6">
        <div className="mb-4 flex items-center justify-between">
          <div>
            <h2 className="text-lg font-semibold text-slate-900 dark:text-white">
              Ventes de la semaine
            </h2>
            <p className="text-sm text-slate-500 dark:text-slate-400">
              Données de démonstration
            </p>
          </div>
          <Badge tone="info">MAD</Badge>
        </div>
        <div className="h-72 w-full">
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
                dataKey="day"
                tickLine={false}
                axisLine={false}
                tick={{ fill: "#94a3b8", fontSize: 12 }}
              />
              <YAxis
                tickLine={false}
                axisLine={false}
                tick={{ fill: "#94a3b8", fontSize: 12 }}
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
                dataKey="ventes"
                stroke="#3b82f6"
                strokeWidth={2.5}
                fill="url(#sales)"
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </Card>

      <Card className="border-dashed p-6 text-center">
        <p className="text-sm text-slate-500 dark:text-slate-400">
          🚀 <strong>Phase 1</strong> — Architecture & authentification
          opérationnelles. Les modules Produits, POS, Achats, Rapports arrivent
          dans les phases suivantes.
        </p>
      </Card>
    </div>
  );
}
