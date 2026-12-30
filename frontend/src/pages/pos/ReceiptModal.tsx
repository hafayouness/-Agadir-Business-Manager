import { CheckCircle2, Download } from "lucide-react";
import { useState } from "react";

import { Button } from "../../components/ui/Button";
import { Badge } from "../../components/ui/Badge";
import { formatCurrency } from "../../utils/format";

import {
  SALE_PAYMENT_LABELS,
  getRemainingAtSale,
  downloadInvoiceFile,
} from "../../utils/invoice";

import type { SaleResponse } from "../../types/sale.types";

interface Props {
  sale: SaleResponse;
  onClose: () => void;
}

export function ReceiptModal({ sale, onClose }: Props) {
  const [downloading, setDownloading] = useState(false);

  const remainingDebt = getRemainingAtSale(sale);

  const handleDownload = async () => {
    setDownloading(true);

    try {
      await downloadInvoiceFile(sale.id, sale.invoiceNumber);
    } catch {
      alert("Erreur lors du téléchargement de la facture");
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-2xl w-full max-w-sm overflow-hidden text-center">
        <div className="p-6 bg-emerald-50 dark:bg-emerald-900/20">
          <CheckCircle2 className="h-16 w-16 text-emerald-500 mx-auto mb-3" />

          <h2 className="text-xl font-bold text-emerald-700 dark:text-emerald-400">
            Vente réussie !
          </h2>

          <p className="text-sm text-emerald-600 mt-1">
            Facture N° {sale.invoiceNumber}
          </p>
        </div>

        <div className="p-6 space-y-4">
          <div className="flex justify-between text-sm">
            <span>Client</span>
            <strong>{sale.customerName || "Client de passage"}</strong>
          </div>

          <div className="flex justify-between text-sm">
            <span>Mode de paiement</span>

            <Badge
              tone={sale.paymentMethod === "CREDIT" ? "warning" : "success"}
            >
              {SALE_PAYMENT_LABELS[sale.paymentMethod]}
            </Badge>
          </div>

          <div className="flex justify-between text-sm">
            <span>Total</span>
            <strong>{formatCurrency(sale.totalAmount)}</strong>
          </div>

          <div className="flex justify-between text-sm">
            <span>Montant reçu</span>
            <strong>{formatCurrency(sale.paidAmount)}</strong>
          </div>

          {sale.paymentMethod === "CASH" && (
            <div className="flex justify-between border-t pt-4 font-bold">
              <span>Monnaie rendue</span>

              <span className="text-emerald-600">
                {formatCurrency(Math.max(0, sale.changeAmount))}
              </span>
            </div>
          )}

          {sale.paymentMethod === "CREDIT" && (
            <div className="rounded-xl bg-red-50 dark:bg-red-900/20 p-4">
              <p className="text-sm text-red-600">Reste à payer à la vente</p>

              <p className="text-2xl font-bold text-red-600">
                {formatCurrency(remainingDebt)}
              </p>
            </div>
          )}

          <Button
            variant="outline"
            onClick={handleDownload}
            loading={downloading}
            className="w-full gap-2"
          >
            <Download className="h-4 w-4" />
            Télécharger la facture PDF
          </Button>

          <Button onClick={onClose} className="w-full">
            Nouvelle vente
          </Button>
        </div>
      </div>
    </div>
  );
}
