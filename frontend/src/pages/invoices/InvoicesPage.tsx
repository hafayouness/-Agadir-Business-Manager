import { useState } from "react";
import { useQuery } from "@tanstack/react-query";

import { FileText, Download, Eye } from "lucide-react";

import { saleService } from "../../services/saleService";
import { useAuthStore } from "../../stores/auth.store";

import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { Button } from "../../components/ui/Button";

import { formatCurrency, formatDate } from "../../utils/format";

import {
  SALE_PAYMENT_LABELS,
  getRemainingAtSale,
  downloadInvoiceFile,
} from "../../utils/invoice";

import { InvoicePreviewModal } from "./InvoicePreviewModal";

export function InvoicesPage() {
  const user = useAuthStore((state) => state.user);

  const {
    data: sales,
    isLoading,
    isError,
    refetch,
  } = useQuery({
    queryKey: ["sales", user?.tenantId, user?.id],
    queryFn: saleService.getAll,
    enabled: !!user,
  });

  const [downloadingId, setDownloadingId] = useState<string | null>(null);

  const [previewSaleId, setPreviewSaleId] = useState<string | null>(null);

  const [search, setSearch] = useState("");

  const [paymentFilter, setPaymentFilter] = useState("ALL");

  const handleDownload = async (saleId: string, invoiceNumber: string) => {
    setDownloadingId(saleId);

    try {
      await downloadInvoiceFile(saleId, invoiceNumber);
    } catch {
      alert("Erreur lors du téléchargement");
    } finally {
      setDownloadingId(null);
    }
  };

  const filteredSales = sales?.filter((sale) => {
    const searchValue = search.toLowerCase().trim();

    const matchesSearch =
      sale.invoiceNumber.toLowerCase().includes(searchValue) ||
      (sale.customerName || "").toLowerCase().includes(searchValue);

    const matchesPayment =
      paymentFilter === "ALL" || sale.paymentMethod === paymentFilter;

    return matchesSearch && matchesPayment;
  });

  if (isLoading) return <Spinner />;

  if (!user || isError) {
    return (
      <Card className="p-8 text-center space-y-4">
        <p className="text-red-600">Impossible de charger les factures.</p>

        {user && (
          <Button variant="outline" onClick={() => refetch()}>
            Réessayer
          </Button>
        )}
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      {/* HEADER */}

      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
          Factures
        </h1>

        <p className="text-sm text-slate-500">
          Historique des ventes et téléchargement des factures.
        </p>
      </div>

      <Card className="p-6">
        {/* RECHERCHE ET FILTRES */}

        <div className="flex flex-col sm:flex-row gap-4 mb-6">
          <input
            type="text"
            placeholder="Rechercher une facture ou un client..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="flex-1 h-10 rounded-lg border border-slate-200 px-4 dark:bg-slate-900 dark:border-slate-700"
          />

          <select
            value={paymentFilter}
            onChange={(e) => setPaymentFilter(e.target.value)}
            aria-label="Filtrer par mode de paiement"
            className="h-10 rounded-lg border border-slate-200 px-4 dark:bg-slate-900 dark:border-slate-700"
          >
            <option value="ALL">Tous les paiements</option>
            <option value="CASH">Espèces</option>
            <option value="CARD">Carte bancaire</option>
            <option value="CREDIT">Crédit</option>
          </select>
        </div>

        {/* TABLEAU */}

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50 dark:bg-slate-800">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">N° Facture</th>

                <th className="px-6 py-3">Date</th>

                <th className="px-6 py-3">Client</th>

                <th className="px-6 py-3">Total</th>

                <th className="px-6 py-3">Reçu à la vente</th>

                <th className="px-6 py-3">Mode</th>

                <th className="px-6 py-3">Reste initial</th>

                <th className="px-6 py-3 rounded-r-lg text-right">Actions</th>
              </tr>
            </thead>

            <tbody>
              {filteredSales?.map((sale) => {
                const remainingDebt = getRemainingAtSale(sale);

                return (
                  <tr
                    key={sale.id}
                    className="border-b last:border-0 dark:border-slate-800"
                  >
                    <td className="px-6 py-4 font-mono font-medium">
                      {sale.invoiceNumber}
                    </td>

                    <td className="px-6 py-4 text-slate-500">
                      {formatDate(sale.createdAt)}
                    </td>

                    <td className="px-6 py-4">
                      {sale.customerName || "Client de passage"}
                    </td>

                    <td className="px-6 py-4 font-bold">
                      {formatCurrency(sale.totalAmount)}
                    </td>

                    <td className="px-6 py-4">
                      <Badge
                        tone={
                          sale.paidAmount >= sale.totalAmount
                            ? "success"
                            : "warning"
                        }
                      >
                        {formatCurrency(sale.paidAmount)}
                      </Badge>
                    </td>

                    <td className="px-6 py-4">
                      <Badge
                        tone={
                          sale.paymentMethod === "CREDIT"
                            ? "warning"
                            : sale.paymentMethod === "CARD"
                              ? "info"
                              : "success"
                        }
                      >
                        {SALE_PAYMENT_LABELS[sale.paymentMethod]}
                      </Badge>
                    </td>

                    <td className="px-6 py-4 font-semibold">
                      {sale.paymentMethod === "CREDIT" ? (
                        <span
                          className={
                            remainingDebt > 0
                              ? "text-red-600"
                              : "text-emerald-600"
                          }
                        >
                          {formatCurrency(remainingDebt)}
                        </span>
                      ) : (
                        <span className="text-slate-400">—</span>
                      )}
                    </td>

                    <td className="px-6 py-4 text-right">
                      <div className="flex justify-end items-center gap-2">
                        <button
                          onClick={() => setPreviewSaleId(sale.id)}
                          className="text-blue-500 hover:text-blue-700 p-2"
                          title="Voir la facture"
                          aria-label="Voir la facture"
                        >
                          <Eye className="h-4 w-4" />
                        </button>

                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() =>
                            handleDownload(sale.id, sale.invoiceNumber)
                          }
                          disabled={downloadingId !== null}
                          loading={downloadingId === sale.id}
                          className="gap-1"
                        >
                          <Download className="h-4 w-4" />
                          PDF
                        </Button>
                      </div>
                    </td>
                  </tr>
                );
              })}

              {(filteredSales?.length ?? 0) === 0 && (
                <tr>
                  <td
                    colSpan={8}
                    className="px-6 py-12 text-center text-slate-500"
                  >
                    <FileText className="h-12 w-12 mx-auto mb-4 text-slate-300" />
                    Aucune facture trouvée.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      {previewSaleId && (
        <InvoicePreviewModal
          saleId={previewSaleId}
          onClose={() => setPreviewSaleId(null)}
        />
      )}
    </div>
  );
}
