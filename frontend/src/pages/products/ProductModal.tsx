import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { productService } from "../../services/productService";
import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { X } from "lucide-react";
import type { Product } from "../../types/product.types";
import { useCategories } from "../../hooks/useCategories";
import { invalidateStockQueries } from "../../utils/stock";

const schema = z.object({
  name: z.string().min(2, "Nom requis"),
  sellingPrice: z.number().min(0, "Prix invalide"),
  purchasePrice: z.number().min(0, "Prix invalide"),
  currentStock: z.number().min(0, "Stock invalide"),
  minimumStock: z.number().min(0, "Stock min invalide"),
  categoryId: z.string().uuid().or(z.literal("")).optional(),
});

interface Props {
  isOpen: boolean;
  onClose: () => void;
  productToEdit?: Product | null;
}

export function ProductModal({ isOpen, onClose, productToEdit }: Props) {
  const queryClient = useQueryClient();
  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<FormValues>({
    resolver: zodResolver(schema) as any,
    defaultValues: {
      currentStock: 0,
      minimumStock: 5,
      sellingPrice: 0,
      purchasePrice: 0,
    },
  });
  const { data: categories = [], isLoading: loadingCategories } =
    useCategories();
  type FormValues = z.infer<typeof schema>;

  useEffect(() => {
    if (productToEdit) {
      reset({
        name: productToEdit.name,
        sellingPrice: productToEdit.sellingPrice,
        purchasePrice: productToEdit.purchasePrice,
        currentStock: productToEdit.currentStock,
        minimumStock: productToEdit.minimumStock,
      });
    } else {
      reset({
        currentStock: 0,
        minimumStock: 5,
        sellingPrice: 0,
        purchasePrice: 0,
        name: "",
      });
    }
  }, [productToEdit, reset, isOpen]);

  const mutation = useMutation({
    mutationFn: (data: FormValues) => {
      if (productToEdit) return productService.update(productToEdit.id, data);
      return productService.create(data);
    },
    onSuccess: () => {
      void invalidateStockQueries(queryClient);
      onClose();
    },
  });

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/50 backdrop-blur-sm animate-fade-in">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-xl w-full max-w-md overflow-hidden">
        <div className="flex items-center justify-between p-6 border-b border-slate-100 dark:border-slate-800">
          <h2 className="text-lg font-bold">
            {productToEdit ? "Modifier le produit" : "Nouveau Produit"}
          </h2>
          <button
            onClick={onClose}
            className="text-slate-400 hover:text-slate-600"
          >
            <X className="h-5 w-5" />
          </button>
        </div>
        <form
          onSubmit={handleSubmit((v) => mutation.mutate(v))}
          className="p-6 space-y-4"
        >
          <Input
            label="Nom du produit"
            {...register("name")}
            error={errors.name?.message}
          />
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Prix d'achat (MAD)"
              type="number"
              step="0.01"
              {...register("purchasePrice", { valueAsNumber: true })}
              error={errors.purchasePrice?.message}
            />
            <Input
              label="Prix de vente (MAD)"
              type="number"
              step="0.01"
              {...register("sellingPrice", { valueAsNumber: true })}
              error={errors.sellingPrice?.message}
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Catégorie</label>

            <select
              {...register("categoryId")}
              disabled={loadingCategories}
              className="w-full rounded-lg border p-2.5
               dark:border-slate-700 dark:bg-slate-800"
            >
              <option value="">
                {loadingCategories ? "Chargement..." : "Sans catégorie"}
              </option>

              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input
              label={productToEdit ? "Stock actuel" : "Stock initial"}
              type="number"
              min={0}
              step={1}
              readOnly={!!productToEdit}
              {...register("currentStock", { valueAsNumber: true })}
              error={errors.currentStock?.message}
            />
            <Input
              label="Stock d'alerte"
              type="number"
              {...register("minimumStock", { valueAsNumber: true })}
              error={errors.minimumStock?.message}
            />
          </div>
          <div className="pt-4 flex gap-3">
            <Button
              type="button"
              variant="outline"
              onClick={onClose}
              className="flex-1"
            >
              Annuler
            </Button>
            <Button
              type="submit"
              loading={mutation.isPending}
              className="flex-1"
            >
              {productToEdit ? "Mettre à jour" : "Enregistrer"}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
