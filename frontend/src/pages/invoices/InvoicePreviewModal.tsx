import { useQuery } from "@tanstack/react-query";
import { X, Download, Printer } from "lucide-react";
import { saleService } from "../../services/saleService";
import { Button } from "../../components/ui/Button";
import { Spinner } from "../../components/ui/Spinner";
import { formatCurrency, formatDate } from "../../utils/format";

interface Props {
  saleId: string | null;
  onClose: () => void;
}

export function InvoicePreviewModal({ saleId, onClose }: Props) {
  const { data: sale, isLoading } = useQuery({
    queryKey: ["sale", saleId],
    queryFn: () => saleService.getById(saleId!),
    enabled: !!saleId,
  });

  if (!saleId) return null;

  const handleDownload = async () => {
    await saleService.downloadInvoice(saleId);
  };

  const handlePrint = () => {
    window.print();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-3xl max-h-[90vh] overflow-hidden flex flex-col">
        <div className="flex justify-between items-center p-4 border-b">
          <h2 className="font-bold text-lg text-gray-900">
            Aperçu de la facture
          </h2>
          <div className="flex gap-2">
            <Button
              size="sm"
              variant="outline"
              onClick={handleDownload}
              className="gap-2"
            >
              <Download className="h-4 w-4" /> PDF
            </Button>
            <Button
              size="sm"
              variant="outline"
              onClick={handlePrint}
              className="gap-2"
            >
              <Printer className="h-4 w-4" /> Imprimer
            </Button>
            <button
              onClick={onClose}
              className="p-2 rounded-lg hover:bg-slate-100"
            >
              <X className="h-5 w-5 text-gray-700" />
            </button>
          </div>
        </div>

        <div className="flex-1 overflow-y-auto p-6 bg-slate-50">
          {isLoading || !sale ? (
            <Spinner />
          ) : (
            <div className="bg-white p-8 rounded-lg shadow-md max-w-2xl mx-auto">
              <div className="flex justify-between items-start pb-4 border-b-2 border-blue-600">
                <div>
                  <h1 className="text-2xl font-bold text-blue-600">
                    Épicerie Al Baraka
                  </h1>
                  <p className="text-xs text-gray-700 mt-1">
                    Adresse • Tél • ICE
                  </p>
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

              <div className="my-4 border-l-4 border-blue-600 p-3 rounded">
                <p className="text-xs text-gray-700 uppercase font-bold">
                  Facturé à
                </p>
                <p className="font-bold text-gray-900">
                  {sale.customerName || "Client de passage"}
                </p>
              </div>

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
                    <tr key={idx} className="border-b">
                      <td className="p-2 text-gray-900">{item.productName}</td>
                      <td className="text-center p-2 text-gray-900">
                        {item.quantity}
                      </td>
                      <td className="text-right p-2 text-gray-900">
                        {item.unitPrice} MAD
                      </td>
                      <td className="text-right p-2 font-bold text-gray-900">
                        {item.totalPrice} MAD
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>

              <div className="flex justify-end">
                <div className="w-64 bg-slate-50 p-4 rounded space-y-1">
                  <div className="flex justify-between text-sm text-gray-900">
                    <span>Total</span>
                    <span className="font-bold">
                      {formatCurrency(sale.totalAmount)}
                    </span>
                  </div>
                  <div className="flex justify-between text-sm text-gray-900">
                    <span>Payé</span>
                    <span className="font-bold">
                      {formatCurrency(sale.paidAmount)}
                    </span>
                  </div>
                  <div className="flex justify-between border-t-2 border-blue-600 pt-2 font-bold text-blue-600">
                    <span>Monnaie</span>
                    <span>{formatCurrency(sale.changeAmount)}</span>
                  </div>
                </div>
              </div>

              <p className="text-center text-xs text-gray-700 italic mt-6">
                Merci de votre visite. À bientôt !
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
