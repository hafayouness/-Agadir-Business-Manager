import { CheckCircle2 } from "lucide-react";
import { Button } from "../../components/ui/Button";
import { formatCurrency } from "../../utils/format";

export function ReceiptModal({
  sale,
  onClose,
}: {
  sale: any;
  onClose: () => void;
}) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm animate-fade-in">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-2xl w-full max-w-sm overflow-hidden text-center">
        <div className="p-6 bg-emerald-50 dark:bg-emerald-900/20">
          <CheckCircle2 className="h-16 w-16 text-emerald-500 mx-auto mb-3" />
          <h2 className="text-xl font-bold text-emerald-700 dark:text-emerald-400">
            Vente Réussie !
          </h2>
          <p className="text-sm text-emerald-600 mt-1">
            Facture N° {sale.invoiceNumber}
          </p>
        </div>
        <div className="p-6 space-y-4">
          <div className="flex justify-between text-sm">
            <span className="text-slate-500">Total</span>
            <span className="font-bold">
              {formatCurrency(sale.totalAmount)}
            </span>
          </div>
          <div className="flex justify-between text-sm">
            <span className="text-slate-500">Montant reçu</span>
            <span className="font-bold">{formatCurrency(sale.paidAmount)}</span>
          </div>
          <div className="flex justify-between text-lg font-bold border-t pt-4">
            <span>Monnaie rendue</span>
            <span className="text-brand-600">
              {formatCurrency(sale.changeAmount)}
            </span>
          </div>
          <Button onClick={onClose} className="w-full mt-4">
            Nouvelle vente
          </Button>
        </div>
      </div>
    </div>
  );
}
