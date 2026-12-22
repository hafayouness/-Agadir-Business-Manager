import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { X } from "lucide-react";

import type { Category, CategoryRequest } from "../../types/category.types";

const categorySchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, "Le nom est obligatoire")
    .max(100, "100 caractères maximum"),

  description: z.string().trim().max(255, "255 caractères maximum"),
});

type FormData = z.infer<typeof categorySchema>;

interface Props {
  category?: Category | null;
  onClose: () => void;
  onSubmit: (data: CategoryRequest) => void;
  isLoading: boolean;
  error?: string;
}

export function CategoryModal({
  category,
  onClose,
  onSubmit,
  isLoading,
  error,
}: Props) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<FormData>({
    resolver: zodResolver(categorySchema),

    defaultValues: {
      name: category?.name ?? "",
      description: category?.description ?? "",
    },
  });

  const submit = (data: FormData) => {
    onSubmit({
      name: data.name,
      description: data.description || null,
    });
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center
                    justify-center bg-black/50 p-4"
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="category-modal-title"
        className="w-full max-w-md rounded-xl bg-white
                   p-6 shadow-xl dark:bg-slate-900"
      >
        <div className="mb-6 flex items-center justify-between">
          <h2 id="category-modal-title" className="text-lg font-semibold">
            {category ? "Modifier la catégorie" : "Nouvelle catégorie"}
          </h2>

          <button
            type="button"
            onClick={onClose}
            disabled={isLoading}
            aria-label="Fermer"
          >
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit(submit)} className="space-y-4">
          <div>
            <label
              htmlFor="category-name"
              className="mb-1 block text-sm font-medium"
            >
              Nom de la catégorie
            </label>

            <input
              id="category-name"
              {...register("name")}
              placeholder="Ex : Alimentation"
              className="w-full rounded-lg border p-2.5
                         dark:border-slate-700 dark:bg-slate-800"
            />

            {errors.name && (
              <p className="mt-1 text-sm text-red-500">{errors.name.message}</p>
            )}
          </div>

          <div>
            <label
              htmlFor="category-description"
              className="mb-1 block text-sm font-medium"
            >
              Description
            </label>

            <textarea
              id="category-description"
              {...register("description")}
              rows={4}
              placeholder="Description de la catégorie"
              className="w-full rounded-lg border p-2.5
                         dark:border-slate-700 dark:bg-slate-800"
            />

            {errors.description && (
              <p className="mt-1 text-sm text-red-500">
                {errors.description.message}
              </p>
            )}
          </div>

          {error && (
            <p
              role="alert"
              className="rounded-lg bg-red-50 p-3
                          text-sm text-red-600"
            >
              {error}
            </p>
          )}

          <div className="flex justify-end gap-3 pt-4">
            <button
              type="button"
              onClick={onClose}
              disabled={isLoading}
              className="rounded-lg border px-4 py-2"
            >
              Annuler
            </button>

            <button
              type="submit"
              disabled={isLoading}
              className="rounded-lg bg-blue-600 px-4 py-2
                         text-white hover:bg-blue-700
                         disabled:opacity-50"
            >
              {isLoading ? "Enregistrement..." : "Enregistrer"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
