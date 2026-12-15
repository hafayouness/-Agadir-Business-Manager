import { useQuery } from "@tanstack/react-query";
import { FileText, Download, Eye } from "lucide-react";
import { useState } from "react";
import { saleService } from "../../services/saleService";
import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { Button } from "../../components/ui/Button";
import { formatCurrency, formatDate } from "../../utils/format";
import { InvoicePreviewModal } from "./InvoicePreviewModal";

export function InvoicesPage() {
  const { data: sales, isLoading } = useQuery({
    queryKey: ["sales"],
    queryFn: saleService.getAll,
  });

  const [downloadingId, setDownloadingId] = useState<string | null>(null);
  const [previewSaleId, setPreviewSaleId] = useState<string | null>(null);

  const handleDownload = async (saleId: string) => {
    setDownloadingId(saleId);
    try {
      await saleService.downloadInvoice(saleId);
    } catch (e) {
      alert("Erreur lors du téléchargement");
    } finally {
      setDownloadingId(null);
    }
  };

  if (isLoading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-white">Factures</h1>
        <p className="text-sm text-slate-500">
          Historique des ventes et téléchargement des factures.
        </p>
      </div>

      <Card className="p-6">
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">N° Facture</th>
                <th className="px-6 py-3">Date</th>
                <th className="px-6 py-3">Client</th>
                <th className="px-6 py-3">Total</th>
                <th className="px-6 py-3">Payé</th>
                <th className="px-6 py-3 rounded-r-lg text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {sales?.map((sale) => (
                <tr key={sale.id} className="border-b last:border-0">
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
                  <td className="px-6 py-4 text-right space-x-2">
                    <button
                      onClick={() => setPreviewSaleId(sale.id)}
                      className="text-blue-500 hover:text-blue-700 p-2"
                      title="Voir la facture"
                    >
                      <Eye className="h-4 w-4" />
                    </button>
                    <Button
                      size="sm"
                      variant="outline"
                      onClick={() => handleDownload(sale.id)}
                      loading={downloadingId === sale.id}
                      className="gap-1"
                    >
                      <Download className="h-4 w-4" /> PDF
                    </Button>
                  </td>
                </tr>
              ))}
              {sales?.length === 0 && (
                <tr>
                  <td
                    colSpan={6}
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
