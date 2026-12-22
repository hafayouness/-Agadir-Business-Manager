import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { isAxiosError } from "axios";
import { Plus, Pencil, Trash2, Search } from "lucide-react";

import { useCategories } from "../../hooks/useCategories";
import { useAuthStore } from "../../stores/auth.store";
import { categoryService } from "../../services/categoryService";
import { CategoryModal } from "./CategoryModal";

import type { Category, CategoryRequest } from "../../types/category.types";

function getErrorMessage(error: unknown): string {
  if (isAxiosError<{ message?: string }>(error)) {
    return error.response?.data?.message || "Une erreur est survenue";
  }

  return "Une erreur est survenue";
}

export function CategoriesPage() {
  const queryClient = useQueryClient();

  const user = useAuthStore((state) => state.user);

  const role = String(user?.role ?? "");

  const canWrite = ["BUSINESS_OWNER", "MANAGER", "STOCK_MANAGER"].includes(
    role,
  );

  const canDelete = ["BUSINESS_OWNER", "MANAGER"].includes(role);

  const [search, setSearch] = useState("");

  const [modalOpen, setModalOpen] = useState(false);

  const [selectedCategory, setSelectedCategory] = useState<Category | null>(
    null,
  );

  const {
    data: categories = [],
    isLoading,
    isError,
    refetch,
  } = useCategories();

  const saveMutation = useMutation({
    mutationFn: ({
      id,
      payload,
    }: {
      id?: string;
      payload: CategoryRequest;
    }) => {
      return id
        ? categoryService.update(id, payload)
        : categoryService.create(payload);
    },

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["categories"],
      });

      queryClient.invalidateQueries({
        queryKey: ["products"],
      });

      setModalOpen(false);
      setSelectedCategory(null);
    },
  });

  const deleteMutation = useMutation({
    mutationFn: categoryService.delete,

    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: ["categories"],
      });

      queryClient.invalidateQueries({
        queryKey: ["products"],
      });
    },
  });

  const handleCreate = () => {
    saveMutation.reset();

    setSelectedCategory(null);
    setModalOpen(true);
  };

  const handleEdit = (category: Category) => {
    saveMutation.reset();

    setSelectedCategory(category);
    setModalOpen(true);
  };

  const handleDelete = (category: Category) => {
    const confirmed = window.confirm(
      `Supprimer la catégorie "${category.name}" ?`,
    );

    if (confirmed) {
      deleteMutation.reset();
      deleteMutation.mutate(category.id);
    }
  };

  const handleSubmit = (payload: CategoryRequest) => {
    saveMutation.mutate({
      id: selectedCategory?.id,
      payload,
    });
  };

  const filteredCategories = categories.filter((category) => {
    const keyword = search.toLowerCase();

    return (
      category.name.toLowerCase().includes(keyword) ||
      (category.description ?? "").toLowerCase().includes(keyword)
    );
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">Catégories</h1>

          <p className="mt-1 text-sm text-slate-500">
            Organisez vos produits par catégorie.
          </p>
        </div>

        {canWrite && (
          <button
            onClick={handleCreate}
            className="flex items-center gap-2 rounded-lg
                       bg-blue-600 px-4 py-2.5 text-white
                       hover:bg-blue-700"
          >
            <Plus size={18} />
            Nouvelle catégorie
          </button>
        )}
      </div>

      <div
        className="flex max-w-md items-center gap-2
                      rounded-lg border bg-white px-3
                      dark:border-slate-700 dark:bg-slate-900"
      >
        <Search size={18} className="text-slate-400" />

        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          aria-label="Rechercher une catégorie"
          placeholder="Rechercher une catégorie..."
          className="w-full bg-transparent py-3 outline-none"
        />
      </div>

      {deleteMutation.isError && (
        <div
          role="alert"
          className="rounded-lg bg-red-50 p-3
                        text-sm text-red-600"
        >
          {getErrorMessage(deleteMutation.error)}
        </div>
      )}

      {/* Tableau */}

      <div
        className="overflow-x-auto rounded-xl border
                      bg-white dark:border-slate-700
                      dark:bg-slate-900"
      >
        {isLoading ? (
          <p className="p-8 text-center">Chargement...</p>
        ) : isError ? (
          <div className="space-y-3 p-8 text-center">
            <p>Impossible de charger les catégories.</p>

            <button onClick={() => refetch()} className="text-blue-600">
              Réessayer
            </button>
          </div>
        ) : filteredCategories.length === 0 ? (
          <p className="p-8 text-center text-slate-500">
            Aucune catégorie trouvée.
          </p>
        ) : (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 dark:bg-slate-800">
              <tr>
                <th className="px-5 py-4">Nom</th>
                <th className="px-5 py-4">Description</th>
                <th className="px-5 py-4 text-right">Actions</th>
              </tr>
            </thead>

            <tbody>
              {filteredCategories.map((category) => (
                <tr
                  key={category.id}
                  className="border-t dark:border-slate-700"
                >
                  <td className="px-5 py-4 font-medium">{category.name}</td>

                  <td className="px-5 py-4 text-slate-500">
                    {category.description || "—"}
                  </td>

                  <td className="px-5 py-4">
                    <div className="flex justify-end gap-3">
                      {canWrite && (
                        <button
                          onClick={() => handleEdit(category)}
                          className="text-blue-600"
                          aria-label={`Modifier ${category.name}`}
                        >
                          <Pencil size={18} />
                        </button>
                      )}

                      {canDelete && (
                        <button
                          disabled={deleteMutation.isPending}
                          onClick={() => handleDelete(category)}
                          className="text-red-600 disabled:opacity-50"
                          aria-label={`Supprimer ${category.name}`}
                        >
                          <Trash2 size={18} />
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <p className="text-sm text-slate-500">
        {filteredCategories.length} catégorie(s)
      </p>

      {modalOpen && (
        <CategoryModal
          key={selectedCategory?.id ?? "new"}
          category={selectedCategory}
          onClose={() => setModalOpen(false)}
          onSubmit={handleSubmit}
          isLoading={saveMutation.isPending}
          error={
            saveMutation.isError
              ? getErrorMessage(saveMutation.error)
              : undefined
          }
        />
      )}
    </div>
  );
}
