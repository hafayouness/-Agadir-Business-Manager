import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";

import {
  Users,
  Truck,
  ArrowDownLeft,
  ArrowUpRight,
  Wallet,
} from "lucide-react";

import { Card } from "../../components/ui/Card";
import { Button } from "../../components/ui/Button";
import { Spinner } from "../../components/ui/Spinner";

import { dashboardService } from "../../services/dashboardService";
import { useAuthStore } from "../../stores/auth.store";
import { formatCurrency } from "../../utils/format";

export function FinancialOverview() {
  const user = useAuthStore((state) => state.user);

  const canView = user?.role === "BUSINESS_OWNER" || user?.role === "MANAGER";

  const {
    data: financial,
    isLoading,
    isError,
    refetch,
  } = useQuery({
    queryKey: ["dashboard-financial", user?.tenantId, user?.id],

    queryFn: dashboardService.getFinancial,

    enabled: !!user && canView,
  });

  if (!canView) return null;

  if (isLoading) return <Spinner />;

  if (isError || !financial) {
    return (
      <Card className="p-6 space-y-3">
        <p className="text-sm text-red-600">
          Impossible de charger les données financières.
        </p>

        <Button variant="outline" size="sm" onClick={() => refetch()}>
          Réessayer
        </Button>
      </Card>
    );
  }

  const monthLabel = new Intl.DateTimeFormat("fr-MA", {
    month: "long",
    year: "numeric",
    timeZone: "UTC",
  }).format(new Date(`${financial.month}-01T00:00:00Z`));

  const cards = [
    {
      title: "Créances clients",
      value: financial.totalCustomerDebt,
      description: "Montants à récupérer",
      icon: Users,
      color: "text-amber-600",
      background: "bg-amber-50 dark:bg-amber-900/20",
      link: "/customers",
    },

    {
      title: "Dettes fournisseurs",
      value: financial.totalSupplierDebt,
      description: "Montants à régler",
      icon: Truck,
      color: "text-red-600",
      background: "bg-red-50 dark:bg-red-900/20",
      link: "/suppliers",
    },

    {
      title: "Règlements clients",
      value: financial.customerPaymentsThisMonth,
      description: monthLabel,
      icon: ArrowDownLeft,
      color: "text-emerald-600",
      background: "bg-emerald-50 dark:bg-emerald-900/20",
      link: "/customers",
    },

    {
      title: "Règlements fournisseurs",
      value: financial.supplierPaymentsThisMonth,
      description: monthLabel,
      icon: ArrowUpRight,
      color: "text-blue-600",
      background: "bg-blue-50 dark:bg-blue-900/20",
      link: "/suppliers",
    },
  ];

  return (
    <section className="space-y-4">
      {/* TITRE */}

      <div className="flex items-center gap-2">
        <Wallet className="h-5 w-5 text-brand-600" />

        <h2 className="text-lg font-semibold text-slate-900 dark:text-white">
          Situation financière
        </h2>
      </div>

      {/* CARTES FINANCIÈRES */}

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {cards.map((card) => {
          const Icon = card.icon;

          return (
            <Card key={card.title} className="p-5">
              <div className="flex items-start justify-between gap-3">
                <div className="min-w-0">
                  <p className="text-sm font-medium text-slate-500">
                    {card.title}
                  </p>

                  <p className={`mt-2 text-2xl font-bold ${card.color}`}>
                    {formatCurrency(card.value)}
                  </p>
                </div>

                <div
                  className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl ${card.background} ${card.color}`}
                >
                  <Icon className="h-5 w-5" />
                </div>
              </div>

              <p className="text-xs text-slate-500 mt-3">{card.description}</p>

              <Link
                to={card.link}
                className="inline-flex items-center gap-1 text-xs font-semibold text-brand-600 hover:underline mt-4"
              >
                Voir les comptes
                <ArrowUpRight className="h-3 w-3" />
              </Link>
            </Card>
          );
        })}
      </div>
    </section>
  );
}
