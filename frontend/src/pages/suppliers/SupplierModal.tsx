import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { supplierService } from "../../services/supplierService";
import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { X } from "lucide-react";
import type { Supplier } from "../../types/supplier.types";

const schema = z.object({
  companyName: z.string().min(2, "Nom de l'entreprise requis"),
  contactName: z.string().optional(),
  phone: z.string().optional(),
  email: z.string().email("Email invalide").optional().or(z.literal("")),
  address: z.string().optional(),
  initialDebt: z.preprocess((val) => Number(val || 0), z.number().min(0)),
});

type FormValues = z.infer<typeof schema>;

export function SupplierModal({
  isOpen,
  onClose,
  supplierToEdit,
}: {
  isOpen: boolean;
  onClose: () => void;
  supplierToEdit?: Supplier | null;
}) {
  const queryClient = useQueryClient();
  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<FormValues>({ resolver: zodResolver(schema) as any });

  useEffect(() => {
    if (supplierToEdit) {
      reset({
        companyName: supplierToEdit.companyName,
        contactName: supplierToEdit.contactName || "",
        phone: supplierToEdit.phone || "",
        email: supplierToEdit.email || "",
        address: supplierToEdit.address || "",
        initialDebt: supplierToEdit.totalDebt,
      });
    } else {
      reset({
        companyName: "",
        contactName: "",
        phone: "",
        email: "",
        address: "",
        initialDebt: 0,
      });
    }
  }, [supplierToEdit, reset, isOpen]);

  const mutation = useMutation({
    mutationFn: (data: FormValues) => {
      if (supplierToEdit)
        return supplierService.update(supplierToEdit.id, data);
      return supplierService.create(data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["suppliers"] });
      onClose();
    },
  });

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/50 backdrop-blur-sm animate-fade-in">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-xl w-full max-w-md">
        <div className="flex items-center justify-between p-6 border-b dark:border-slate-800">
          <h2 className="text-lg font-bold">
            {supplierToEdit ? "Modifier le fournisseur" : "Nouveau Fournisseur"}
          </h2>
          <button onClick={onClose}>
            <X className="h-5 w-5 text-slate-400" />
          </button>
        </div>
        <form
          onSubmit={handleSubmit((v) => mutation.mutate(v))}
          className="p-6 space-y-4"
        >
          <Input
            label="Nom de l'entreprise"
            {...register("companyName")}
            error={errors.companyName?.message}
          />
          <Input label="Nom du contact" {...register("contactName")} />
          <Input label="Téléphone" {...register("phone")} />
          <Input
            label="Email"
            type="email"
            {...register("email")}
            error={errors.email?.message}
          />
          <Input label="Adresse" {...register("address")} />
          <Input
            label={
              supplierToEdit ? "Dette actuelle (MAD)" : "Dette initiale (MAD)"
            }
            type="number"
            step="0.01"
            min={0}
            {...register("initialDebt")}
            readOnly={!!supplierToEdit}
          />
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
              Enregistrer
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
