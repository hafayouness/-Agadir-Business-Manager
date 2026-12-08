import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Plus, ShoppingCart } from "lucide-react";
import { purchaseService } from "../../services/purchase.service";
import { Button } from "../../components/ui/Button";
import { Card } from "../../components/ui/Card";
import { Spinner } from "../../components/ui/Spinner";
import { formatCurrency, formatDate } from "../../utils/format";
import { PurchaseModal } from "./PurchaseModal";

export function PurchasesPage() {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const { data: purchases, isLoading } = useQuery({
    queryKey: ["purchases"],
    queryFn: purchaseService.getAll,
  });

  if (isLoading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold">Achats</h1>
          <p className="text-sm text-slate-500">
            Gérez vos approvisionnements fournisseurs.
          </p>
        </div>
        <Button onClick={() => setIsModalOpen(true)} className="gap-2">
          <Plus className="h-4 w-4" /> Nouvel Achat
        </Button>
      </div>

      <Card className="p-6">
        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">Référence</th>
                <th className="px-6 py-3">Fournisseur</th>
                <th className="px-6 py-3">Date</th>
                <th className="px-6 py-3">Total</th>
                <th className="px-6 py-3 rounded-r-lg">Reste à payer</th>
              </tr>
            </thead>
            <tbody>
              {purchases?.map((p) => (
                <tr key={p.id} className="border-b last:border-0">
                  <td className="px-6 py-4 font-mono font-medium">
                    {p.referenceNumber}
                  </td>
                  <td className="px-6 py-4">{p.supplierName}</td>
                  <td className="px-6 py-4 text-slate-500">
                    {formatDate(p.createdAt)}
                  </td>
                  <td className="px-6 py-4 font-bold">
                    {formatCurrency(p.totalAmount)}
                  </td>
                  <td className="px-6 py-4 text-red-600 font-bold">
                    {formatCurrency(p.remainingDebt)}
                  </td>
                </tr>
              ))}
              {purchases?.length === 0 && (
                <tr>
                  <td
                    colSpan={5}
                    className="px-6 py-12 text-center text-slate-500"
                  >
                    <ShoppingCart className="h-12 w-12 mx-auto mb-4 text-slate-300" />
                    Aucun achat enregistré.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      <PurchaseModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
      />
    </div>
  );
}
