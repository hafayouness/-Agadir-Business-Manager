import { useState } from "react";
import type { FormEvent } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { X } from "lucide-react";
import axios from "axios";

import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { stockService } from "../../services/stockService";
import { invalidateStockQueries } from "../../utils/stock";
import type { Product } from "../../types/product.types";

interface Props {
  product: Product;
  onClose: () => void;
}

export function StockAdjustmentModal({ product, onClose }: Props) {
  const queryClient = useQueryClient();

  const [countedStock, setCountedStock] = useState(
    String(product.currentStock),
  );

  const [reason, setReason] = useState("");

  const counted = Number(countedStock);

  const difference = counted - product.currentStock;

  const validQuantity =
    countedStock.trim() !== "" &&
    Number.isInteger(counted) &&
    counted >= 0 &&
    counted <= 2147483647;

  const isValid =
    validQuantity &&
    difference !== 0 &&
    reason.trim().length > 0 &&
    reason.trim().length <= 255;

  const mutation = useMutation({
    mutationFn: stockService.adjustStock,

    onSuccess: async () => {
      await invalidateStockQueries(queryClient);
      onClose();
    },
  });

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (!isValid || mutation.isPending) return;

    mutation.mutate({
      productId: product.id,
      expectedStock: product.currentStock,
      countedStock: counted,
      reason: reason.trim(),
    });
  };

  const errorMessage = axios.isAxiosError<{ message?: string }>(mutation.error)
    ? mutation.error.response?.data?.message || "Impossible d'ajuster le stock."
    : "Une erreur est survenue.";

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="adjustment-title"
        className="w-full max-w-lg rounded-2xl bg-white shadow-xl dark:bg-slate-900"
      >
        <div className="flex items-center justify-between border-b border-slate-200 p-5 dark:border-slate-700">
          <div>
            <h2 id="adjustment-title" className="text-lg font-bold">
              Ajustement de stock
            </h2>

            <p className="text-sm text-slate-500">{product.name}</p>
          </div>

          <button
            type="button"
            aria-label="Fermer"
            disabled={mutation.isPending}
            onClick={onClose}
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5 p-6">
          <Input
            label="Stock théorique"
            value={product.currentStock}
            readOnly
            className="bg-slate-100 dark:bg-slate-800"
          />

          <Input
            label="Stock réellement compté"
            type="number"
            min={0}
            max={2147483647}
            step={1}
            required
            value={countedStock}
            onChange={(e) => setCountedStock(e.target.value)}
          />

          <div className="rounded-xl bg-slate-50 p-4 dark:bg-slate-800">
            <p className="text-sm text-slate-500">Différence de stock</p>

            <p
              className={`text-2xl font-bold ${
                difference < 0
                  ? "text-red-500"
                  : difference > 0
                    ? "text-emerald-500"
                    : "text-slate-500"
              }`}
            >
              {validQuantity
                ? `${difference > 0 ? "+" : ""}${difference}`
                : "—"}
            </p>
          </div>

          <div>
            <label
              htmlFor="stock-reason"
              className="mb-2 block text-sm font-medium"
            >
              Motif de l'ajustement
            </label>

            <textarea
              id="stock-reason"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="Perte, casse, erreur d'inventaire..."
              required
              maxLength={255}
              rows={3}
              className="w-full rounded-lg border border-slate-200 p-3 text-sm dark:border-slate-700 dark:bg-slate-800"
            />
          </div>

          {mutation.isError && (
            <p
              role="alert"
              className="rounded-lg bg-red-50 p-3 text-sm text-red-600"
            >
              {errorMessage}
            </p>
          )}

          <div className="flex justify-end gap-3">
            <Button
              type="button"
              variant="outline"
              disabled={mutation.isPending}
              onClick={onClose}
            >
              Annuler
            </Button>

            <Button
              type="submit"
              loading={mutation.isPending}
              disabled={!isValid}
            >
              Confirmer
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
