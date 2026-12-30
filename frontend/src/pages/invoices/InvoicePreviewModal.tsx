import { useState } from "react";
import { createPortal } from "react-dom";
import { useQuery } from "@tanstack/react-query";
import { X, Download, Printer } from "lucide-react";

import { saleService } from "../../services/saleService";
import { Button } from "../../components/ui/Button";
import { Spinner } from "../../components/ui/Spinner";
import { Badge } from "../../components/ui/Badge";

import { formatCurrency, formatDate } from "../../utils/format";

import {
  SALE_PAYMENT_LABELS,
  getRemainingAtSale,
  downloadInvoiceFile,
} from "../../utils/invoice";

import { useAuthStore } from "../../stores/auth.store";

interface Props {
  saleId: string | null;
  onClose: () => void;
}

export function InvoicePreviewModal({ saleId, onClose }: Props) {
  const user = useAuthStore((state) => state.user);

  const [downloading, setDownloading] = useState(false);

  const {
    data: sale,
    isLoading,
    isError,
    refetch,
  } = useQuery({
    queryKey: ["sale", user?.tenantId, user?.id, saleId],
    queryFn: () => saleService.getById(saleId!),
    enabled: !!saleId && !!user,
  });

  if (!saleId) return null;

  const handleDownload = async () => {
    if (!sale) return;

    setDownloading(true);

    try {
      await downloadInvoiceFile(sale.id, sale.invoiceNumber);
    } catch {
      alert("Erreur lors du téléchargement de la facture");
    } finally {
      setDownloading(false);
    }
  };

  const handlePrint = () => {
    if (sale) window.print();
  };

  return createPortal(
    <div
      id="invoice-preview-modal"
      role="dialog"
      aria-modal="true"
      aria-label="Aperçu de la facture"
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm"
    >
      <style>{`
        @media print {
          body > :not(#invoice-preview-modal) {
            display: none !important;
          }

          #invoice-preview-modal {
            position: static !important;
            display: block !important;
            background: white !important;
            padding: 0 !important;
          }

          #invoice-preview-panel {
            width: 100% !important;
            max-width: none !important;
            max-height: none !important;
            overflow: visible !important;
            box-shadow: none !important;
          }

          #invoice-preview-toolbar {
            display: none !important;
          }

          #invoice-preview-scroll {
            overflow: visible !important;
            background: white !important;
            padding: 0 !important;
          }

          #invoice-print-area {
            box-shadow: none !important;
            max-width: none !important;
            print-color-adjust: exact;
            -webkit-print-color-adjust: exact;
          }
        }
      `}</style>

      <div
        id="invoice-preview-panel"
        className="bg-white rounded-2xl shadow-2xl w-full max-w-3xl max-h-[90vh] overflow-hidden flex flex-col"
      >
        {/* HEADER */}

        <div
          id="invoice-preview-toolbar"
          className="flex justify-between items-center p-4 border-b"
        >
          <h2 className="font-bold text-lg text-gray-900">
            Aperçu de la facture
          </h2>

          <div className="flex gap-2">
            <Button
              size="sm"
              variant="outline"
              onClick={handleDownload}
              loading={downloading}
              disabled={!sale}
              className="gap-2"
            >
              <Download className="h-4 w-4" />
              PDF
            </Button>

            <Button
              size="sm"
              variant="outline"
              onClick={handlePrint}
              disabled={!sale}
              className="gap-2"
            >
              <Printer className="h-4 w-4" />
              Imprimer
            </Button>

            <button
              onClick={onClose}
              aria-label="Fermer"
              className="p-2 rounded-lg hover:bg-slate-100"
            >
              <X className="h-5 w-5 text-gray-700" />
            </button>
          </div>
        </div>

        {/* CONTENU */}

        <div
          id="invoice-preview-scroll"
          className="flex-1 overflow-y-auto p-6 bg-slate-50"
        >
          {isLoading ? (
            <Spinner />
          ) : isError || !sale ? (
            <div className="text-center p-8 space-y-4">
              <p className="text-red-600">Impossible de charger la facture.</p>

              <Button variant="outline" onClick={() => refetch()}>
                Réessayer
              </Button>
            </div>
          ) : (
            <div
              id="invoice-print-area"
              className="bg-white p-8 rounded-lg shadow-md max-w-2xl mx-auto"
            >
              {/* INFORMATIONS ENTREPRISE */}

              <div className="flex justify-between items-start pb-4 border-b-2 border-blue-600">
                <div>
                  <h1 className="text-2xl font-bold text-blue-600">
                    {user?.tenantName || "Entreprise"}
                  </h1>
                </div>

                <div className="text-right">
                  <h2 className="text-2xl font-bold text-blue-600">FACTURE</h2>

                  <p className="text-sm font-bold text-gray-900">
                    N° {sale.invoiceNumber}
                  </p>

                  <p className="text-xs text-gray-700">
                    {formatDate(sale.createdAt)}
                  </p>
                </div>
              </div>

              {/* CLIENT */}

              <div className="my-4 border-l-4 border-blue-600 bg-slate-50 p-3 rounded">
                <p className="text-xs text-gray-700 uppercase font-bold">
                  Facturé à
                </p>

                <p className="font-bold text-gray-900">
                  {sale.customerName || "Client de passage"}
                </p>
              </div>

              {/* MODE DE PAIEMENT */}

              <div className="mb-4">
                <Badge
                  tone={sale.paymentMethod === "CREDIT" ? "warning" : "success"}
                >
                  {SALE_PAYMENT_LABELS[sale.paymentMethod]}
                </Badge>
              </div>

              {/* PRODUITS */}

              <div className="overflow-x-auto">
                <table className="w-full text-sm mb-4">
                  <thead className="bg-blue-600 text-white">
                    <tr>
                      <th className="text-left p-2">Produit</th>
                      <th className="text-center p-2">Qté</th>
                      <th className="text-right p-2">Prix Unit.</th>
                      <th className="text-right p-2">Total</th>
                    </tr>
                  </thead>

                  <tbody>
                    {sale.items.map((item, idx) => (
                      <tr key={`${item.productId}-${idx}`} className="border-b">
                        <td className="p-2 text-gray-900">
                          {item.productName}
                        </td>

                        <td className="text-center p-2 text-gray-900">
                          {item.quantity}
                        </td>

                        <td className="text-right p-2 text-gray-900">
                          {formatCurrency(item.unitPrice)}
                        </td>

                        <td className="text-right p-2 font-bold text-gray-900">
                          {formatCurrency(item.totalPrice)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* TOTAUX */}

              <div className="flex justify-end">
                <div className="w-full max-w-xs bg-slate-50 p-4 rounded space-y-3">
                  <div className="flex justify-between text-sm text-gray-900">
                    <span>Total</span>

                    <strong>{formatCurrency(sale.totalAmount)}</strong>
                  </div>

                  <div className="flex justify-between text-sm text-gray-900">
                    <span>Montant reçu à la vente</span>

                    <strong>{formatCurrency(sale.paidAmount)}</strong>
                  </div>

                  {sale.paymentMethod === "CASH" && (
                    <div className="flex justify-between border-t-2 border-blue-600 pt-2 font-bold text-emerald-600">
                      <span>Monnaie rendue</span>

                      <span>
                        {formatCurrency(Math.max(0, sale.changeAmount))}
                      </span>
                    </div>
                  )}

                  {sale.paymentMethod === "CREDIT" && (
                    <div className="border-t pt-3 space-y-2">
                      <div className="flex justify-between font-bold text-red-600">
                        <span>Reste initial</span>

                        <span>{formatCurrency(getRemainingAtSale(sale))}</span>
                      </div>

                      <p className="text-xs text-slate-500">
                        Montant restant au moment de la vente, hors règlements
                        ultérieurs.
                      </p>
                    </div>
                  )}
                </div>
              </div>

              <p className="text-center text-xs text-gray-700 italic mt-6">
                Merci de votre visite. À bientôt !
              </p>
            </div>
          )}
        </div>
      </div>
    </div>,

    document.body,
  );
}
