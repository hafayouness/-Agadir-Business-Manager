import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Plus, Search, Trash2, Package, Pencil } from "lucide-react";
import { productService } from "../../services/productService";
import { Button } from "../../components/ui/Button";
import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { ConfirmModal } from "../../components/ui/ConfirmModal";
import { formatCurrency } from "../../utils/format";
import { ProductModal } from "./ProductModal";
import type { Product } from "../../types/product.types";

export function ProductsPage() {
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [productToEdit, setProductToEdit] = useState<Product | null>(null);
  const [search, setSearch] = useState("");
  const [productToDelete, setProductToDelete] = useState<Product | null>(null);
  const [isConfirmOpen, setIsConfirmOpen] = useState(false);

  const { data: products, isLoading } = useQuery({
    queryKey: ["products"],
    queryFn: productService.getAll,
  });

  const deleteMutation = useMutation({
    mutationFn: productService.delete,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["products"] }),
  });

  const openEditModal = (product: Product) => {
    setProductToEdit(product);
    setIsModalOpen(true);
  };

  const closeModal = () => {
    setProductToEdit(null);
    setIsModalOpen(false);
  };
  const handleDeleteClick = (product: Product) => {
    setProductToDelete(product);
    setIsConfirmOpen(true);
  };

  const confirmDelete = () => {
    if (productToDelete) {
      deleteMutation.mutate(productToDelete.id);
    }
  };

  const filteredProducts = products?.filter((p) => {
    const keyword = search.toLowerCase();

    return (
      p.name.toLowerCase().includes(keyword) ||
      (p.categoryName ?? "").toLowerCase().includes(keyword)
    );
  });

  if (isLoading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            Produits
          </h1>
          <p className="text-sm text-slate-500">
            Gérez votre catalogue et vos prix.
          </p>
        </div>
        <Button onClick={() => setIsModalOpen(true)} className="gap-2">
          <Plus className="h-4 w-4" /> Nouveau Produit
        </Button>
      </div>

      <Card className="p-6">
        <div className="relative flex-1 max-w-md mb-6">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
          <input
            placeholder="Rechercher un produit..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full h-10 pl-10 pr-4 rounded-lg border border-slate-200 text-sm focus:border-brand-500 focus:outline-none dark:border-slate-700 dark:bg-slate-900"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50 dark:bg-slate-800/50">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">Produit</th>
                <th className="px-6 py-3">Catégorie</th>
                <th className="px-6 py-3">Prix Vente</th>
                <th className="px-6 py-3">Stock</th>
                <th className="px-6 py-3 rounded-r-lg text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredProducts?.map((product) => (
                <tr
                  key={product.id}
                  className="border-b border-slate-100 last:border-0 dark:border-slate-800"
                >
                  <td className="px-6 py-4 font-medium text-slate-900 dark:text-white">
                    {product.name}
                  </td>
                  <td className="px-6 py-4">
                    <span
                      className="rounded-full bg-blue-50 px-3 py-1
                   text-xs font-medium text-blue-700
                   dark:bg-blue-900/30 dark:text-blue-300"
                    >
                      {product.categoryName || "Sans catégorie"}
                    </span>
                  </td>
                  <td className="px-6 py-4 font-semibold">
                    {formatCurrency(product.sellingPrice)}
                  </td>
                  <td className="px-6 py-4">
                    <Badge
                      tone={
                        product.currentStock <= product.minimumStock
                          ? "danger"
                          : "success"
                      }
                    >
                      {product.currentStock} en stock
                    </Badge>
                  </td>
                  <td className="px-6 py-4 text-right space-x-2">
                    <button
                      onClick={() => openEditModal(product)}
                      className="text-blue-500 hover:text-blue-700 p-2"
                    >
                      <Pencil className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => handleDeleteClick(product)}
                      className="text-red-500 hover:text-red-700 p-2"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </td>
                </tr>
              ))}
              {filteredProducts?.length === 0 && (
                <tr>
                  <td
                    colSpan={5}
                    className="px-6 py-12 text-center text-slate-500"
                  >
                    <Package className="h-12 w-12 mx-auto mb-4 text-slate-300" />
                    Aucun produit trouvé.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      <ProductModal
        isOpen={isModalOpen}
        onClose={closeModal}
        productToEdit={productToEdit}
      />
      <ConfirmModal
        isOpen={isConfirmOpen}
        title="Supprimer ce produit ?"
        message={`Êtes-vous sûr de vouloir supprimer "${productToDelete?.name}" ? Cette action est irréversible.`}
        confirmText="Oui, supprimer"
        onConfirm={confirmDelete}
        onCancel={() => {
          setIsConfirmOpen(false);
          setProductToDelete(null);
        }}
        isLoading={deleteMutation.isPending}
      />
    </div>
  );
}
