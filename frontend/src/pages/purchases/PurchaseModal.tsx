import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { X, Plus, Trash2, Package, ChevronDown } from "lucide-react";
import { supplierService } from "../../services/supplierService";
import { productService } from "../../services/productService";
import { purchaseService } from "../../services/purchase.service";
import { Button } from "../../components/ui/Button";
import { formatCurrency } from "../../utils/format";
import { invalidateStockQueries } from "../../utils/stock";

interface Props {
  isOpen: boolean;
  onClose: () => void;
}

interface LineItem {
  productId: string;
  quantity: number;
  unitPrice: number;
}

export function PurchaseModal({ isOpen, onClose }: Props) {
  const queryClient = useQueryClient();
  const [supplierId, setSupplierId] = useState("");
  const [paidAmount, setPaidAmount] = useState(0);
  const [items, setItems] = useState<LineItem[]>([]);

  const { data: suppliers } = useQuery({
    queryKey: ["suppliers"],
    queryFn: supplierService.getAll,
  });
  const { data: products } = useQuery({
    queryKey: ["products"],
    queryFn: productService.getAll,
  });

  const mutation = useMutation({
    mutationFn: purchaseService.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["purchases"] });
      void invalidateStockQueries(queryClient);
      queryClient.invalidateQueries({ queryKey: ["suppliers"] });
      resetForm();
      onClose();
    },
  });

  const resetForm = () => {
    setSupplierId("");
    setItems([]);
    setPaidAmount(0);
  };

  const addLine = () => {
    if (!products || products.length === 0) return;
    setItems([
      ...items,
      {
        productId: products[0].id,
        quantity: 1,
        unitPrice: products[0].purchasePrice,
      },
    ]);
  };

  const updateLine = (idx: number, field: keyof LineItem, value: any) => {
    const copy = [...items];
    copy[idx] = { ...copy[idx], [field]: value };
    if (field === "productId") {
      const p = products?.find((pr) => pr.id === value);
      if (p) copy[idx].unitPrice = p.purchasePrice;
    }
    setItems(copy);
  };

  const removeLine = (idx: number) =>
    setItems(items.filter((_, i) => i !== idx));

  const total = items.reduce((sum, i) => sum + i.quantity * i.unitPrice, 0);

  const handleSubmit = () => {
    if (!supplierId || items.length === 0) return;
    mutation.mutate({ supplierId, items, paidAmount });
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm overflow-y-auto">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-2xl w-full max-w-4xl animate-scale-in">
        {/* Header */}
        <div className="flex justify-between items-center p-6 border-b border-slate-100 dark:border-slate-800">
          <div>
            <h2 className="text-xl font-bold text-slate-900 dark:text-white">
              Nouvel Achat
            </h2>
            <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
              Enregistrez un approvisionnement fournisseur
            </p>
          </div>
          <button
            onClick={onClose}
            className="p-2 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
          >
            <X className="h-5 w-5 text-slate-400" />
          </button>
        </div>

        <div className="p-6 space-y-6">
          <div>
            <label className="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
              Fournisseur
            </label>
            <div className="relative">
              <select
                value={supplierId}
                onChange={(e) => setSupplierId(e.target.value)}
                className="w-full h-12 pl-4 pr-10 rounded-xl border border-slate-200 bg-white text-sm font-medium text-slate-900 appearance-none focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none dark:border-slate-700 dark:bg-slate-800 dark:text-white transition-all cursor-pointer"
              >
                <option
                  value=""
                  className="bg-white text-slate-900 dark:bg-slate-900 dark:text-white"
                >
                  Sélectionner un fournisseur...
                </option>
                {suppliers?.map((s) => (
                  <option
                    key={s.id}
                    value={s.id}
                    className="bg-white text-slate-900 dark:bg-slate-900 dark:text-white"
                  >
                    {s.companyName}
                  </option>
                ))}
              </select>
              <ChevronDown className="absolute right-4 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400 pointer-events-none" />
            </div>
          </div>

          <div>
            <div className="flex justify-between items-center mb-3">
              <label className="text-sm font-semibold text-slate-700 dark:text-slate-300">
                Produits achetés ({items.length})
              </label>
              <Button size="sm" onClick={addLine} className="gap-2">
                <Plus className="h-3.5 w-3.5" /> Ajouter un produit
              </Button>
            </div>

            <div className="space-y-3">
              {items.length === 0 && (
                <div className="flex flex-col items-center justify-center p-8 border-2 border-dashed border-slate-200 dark:border-slate-700 rounded-xl bg-slate-50 dark:bg-slate-800/50">
                  <Package className="h-10 w-10 text-slate-300 dark:text-slate-600 mb-2" />
                  <p className="text-sm text-slate-500">Aucun produit ajouté</p>
                  <p className="text-xs text-slate-400 mt-1">
                    Cliquez sur "Ajouter un produit" pour commencer
                  </p>
                </div>
              )}

              {items.map((line, idx) => (
                <div
                  key={idx}
                  className="grid grid-cols-12 gap-3 items-center p-3 rounded-xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-700"
                >
                  <div className="col-span-5 relative">
                    <select
                      value={line.productId}
                      onChange={(e) =>
                        updateLine(idx, "productId", e.target.value)
                      }
                      className="w-full h-10 pl-3 pr-8 rounded-lg border border-slate-200 bg-white text-sm appearance-none focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none dark:border-slate-600 dark:bg-slate-900 dark:text-white transition-all cursor-pointer"
                    >
                      {products?.map((p) => (
                        <option
                          key={p.id}
                          value={p.id}
                          className="bg-white text-slate-900 dark:bg-slate-900 dark:text-white"
                        >
                          {p.name}
                        </option>
                      ))}
                    </select>
                    <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 h-3.5 w-3.5 text-slate-400 pointer-events-none" />
                  </div>

                  <div className="col-span-2">
                    <input
                      type="number"
                      min={1}
                      value={line.quantity}
                      onChange={(e) =>
                        updateLine(idx, "quantity", Number(e.target.value))
                      }
                      className="w-full h-10 px-3 rounded-lg border border-slate-200 bg-white text-sm text-center focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none dark:border-slate-600 dark:bg-slate-900 dark:text-white transition-all"
                      placeholder="Qté"
                    />
                  </div>

                  <div className="col-span-2">
                    <input
                      type="number"
                      min={0}
                      step="0.01"
                      value={line.unitPrice}
                      onChange={(e) =>
                        updateLine(idx, "unitPrice", Number(e.target.value))
                      }
                      className="w-full h-10 px-3 rounded-lg border border-slate-200 bg-white text-sm text-center focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none dark:border-slate-600 dark:bg-slate-900 dark:text-white transition-all"
                      placeholder="Prix"
                    />
                  </div>

                  <div className="col-span-2 text-right">
                    <span className="text-sm font-bold text-slate-900 dark:text-white">
                      {formatCurrency(line.quantity * line.unitPrice)}
                    </span>
                  </div>

                  <div className="col-span-1 flex justify-end">
                    <button
                      onClick={() => removeLine(idx)}
                      className="p-2 rounded-lg text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 transition-colors"
                      title="Supprimer"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {items.length > 0 && (
            <div className="bg-linear-to-br from-brand-50 to-white dark:from-slate-800 dark:to-slate-900 p-5 rounded-xl border border-brand-100 dark:border-slate-700 space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-base font-semibold text-slate-700 dark:text-slate-300">
                  Total à payer
                </span>
                <span className="text-2xl font-bold text-brand-600">
                  {formatCurrency(total)}
                </span>
              </div>

              <div className="pt-3 border-t border-brand-100 dark:border-slate-700">
                <label className="block text-sm font-medium text-slate-600 dark:text-slate-400 mb-1">
                  Montant payé immédiatement (MAD)
                </label>
                <input
                  type="number"
                  min={0}
                  step="0.01"
                  value={paidAmount || ""}
                  onChange={(e) =>
                    setPaidAmount(
                      e.target.value === "" ? 0 : Number(e.target.value),
                    )
                  }
                  className="w-full h-11 px-4 rounded-xl border border-slate-200 bg-white text-base font-semibold focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none dark:border-slate-600 dark:bg-slate-900 dark:text-white transition-all"
                />
              </div>

              <div className="flex justify-between items-center pt-2">
                <span className="text-sm text-slate-600 dark:text-slate-400">
                  Reste à devoir au fournisseur
                </span>
                <span
                  className={`text-lg font-bold ${total - (paidAmount || 0) > 0 ? "text-red-600" : "text-emerald-600"}`}
                >
                  {formatCurrency(Math.max(0, total - (paidAmount || 0)))}
                </span>
              </div>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-slate-100 dark:border-slate-800 flex gap-3 bg-slate-50 dark:bg-slate-900/50 rounded-b-2xl">
          <Button variant="outline" onClick={onClose} className="flex-1">
            Annuler
          </Button>
          <Button
            onClick={handleSubmit}
            loading={mutation.isPending}
            disabled={!supplierId || items.length === 0}
            className="flex-1"
          >
            Valider l'achat
          </Button>
        </div>
      </div>
    </div>
  );
}
