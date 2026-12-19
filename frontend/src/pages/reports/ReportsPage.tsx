import { useQuery } from "@tanstack/react-query";
import { Download, Package, TrendingUp, Wallet, Boxes } from "lucide-react";
import { reportService } from "../../services/report.service";
import { Card } from "../../components/ui/Card";
import { Button } from "../../components/ui/Button";
import { Spinner } from "../../components/ui/Spinner";
import { formatCurrency } from "../../utils/format";

export function ReportsPage() {
  const { data: topProducts, isLoading: loadingTop } = useQuery({
    queryKey: ["report-top-products"],
    queryFn: reportService.getTopProducts,
  });
  const { data: stockValue, isLoading: loadingStock } = useQuery({
    queryKey: ["report-stock-value"],
    queryFn: reportService.getStockValue,
  });

  if (loadingTop || loadingStock) return <Spinner />;

  const handleExport = async () => {
    await reportService.exportProducts();
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-white">Rapports</h1>
          <p className="text-sm text-slate-600">Analyse de vos performances</p>
        </div>
        <Button onClick={handleExport} className="gap-2">
          <Download className="h-4 w-4" /> Exporter Excel
        </Button>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-slate-500">Valeur d'achat du stock</p>
              <p className="mt-2 text-2xl font-bold text-slate-900">
                {formatCurrency(stockValue?.totalPurchaseValue || 0)}
              </p>
            </div>
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-50 text-brand-600">
              <Wallet className="h-5 w-5" />
            </div>
          </div>
        </Card>
        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-slate-500">
                Valeur de vente potentielle
              </p>
              <p className="mt-2 text-2xl font-bold text-emerald-600">
                {formatCurrency(stockValue?.totalSellingValue || 0)}
              </p>
            </div>
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-50 text-emerald-600">
              <TrendingUp className="h-5 w-5" />
            </div>
          </div>
        </Card>
        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-slate-500">Produits en catalogue</p>
              <p className="mt-2 text-2xl font-bold text-slate-900">
                {stockValue?.totalProducts || 0}
              </p>
            </div>
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-50 text-purple-600">
              <Package className="h-5 w-5" />
            </div>
          </div>
        </Card>
        <Card className="p-5">
          <div className="flex items-start justify-between">
            <div>
              <p className="text-sm text-slate-500">Quantité totale en stock</p>
              <p className="mt-2 text-2xl font-bold text-slate-900">
                {stockValue?.totalQuantity || 0}
              </p>
            </div>
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-orange-50 text-orange-600">
              <Boxes className="h-5 w-5" />
            </div>
          </div>
        </Card>
      </div>

      {/* Top produits */}
      <Card className="p-6">
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-slate-900">
            Top produits vendus
          </h2>
          <p className="text-sm text-slate-500">
            Les produits qui génèrent le plus de chiffre d'affaires
          </p>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50">
              <tr>
                <th className="px-4 py-3 rounded-l-lg">Produit</th>
                <th className="px-4 py-3 text-right">Quantité vendue</th>
                <th className="px-4 py-3 text-right">Chiffre d'affaires</th>
                <th className="px-4 py-3 rounded-r-lg text-right">Bénéfice</th>
              </tr>
            </thead>
            <tbody>
              {topProducts?.slice(0, 10).map((p, idx) => (
                <tr key={p.productId} className="border-b last:border-0">
                  <td className="px-4 py-3 font-medium">
                    <span className="text-slate-400 mr-2">#{idx + 1}</span>
                    {p.productName}
                  </td>
                  <td className="px-4 py-3 text-right">
                    {p.totalQuantitySold}
                  </td>
                  <td className="px-4 py-3 text-right font-bold">
                    {formatCurrency(p.totalRevenue)}
                  </td>
                  <td className="px-4 py-3 text-right font-bold text-emerald-600">
                    {formatCurrency(p.totalProfit)}
                  </td>
                </tr>
              ))}
              {topProducts?.length === 0 && (
                <tr>
                  <td
                    colSpan={4}
                    className="px-4 py-12 text-center text-slate-500"
                  >
                    Aucune vente enregistrée.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>
    </div>
  );
}
