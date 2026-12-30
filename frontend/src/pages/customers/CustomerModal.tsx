import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { customerService } from "../../services/customerService";
import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { X } from "lucide-react";
import type { Customer } from "../../types/customer.types";

const schema = z.object({
  fullName: z.string().min(2, "Nom requis"),
  phone: z.string().optional(),
  email: z.string().email("Email invalide").optional().or(z.literal("")),
  address: z.string().optional(),
  initialDebt: z.preprocess((val) => Number(val || 0), z.number().min(0)),
});
type FormInput = z.input<typeof schema>;
type FormValues = z.output<typeof schema>;

export function CustomerModal({
  isOpen,
  onClose,
  customerToEdit,
}: {
  isOpen: boolean;
  onClose: () => void;
  customerToEdit?: Customer | null;
}) {
  const queryClient = useQueryClient();
  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<FormInput, any, FormValues>({ resolver: zodResolver(schema) });

  useEffect(() => {
    if (customerToEdit) {
      reset({
        fullName: customerToEdit.fullName,
        phone: customerToEdit.phone || "",
        email: customerToEdit.email || "",
        address: customerToEdit.address || "",
        initialDebt: customerToEdit.totalDebt,
      });
    } else {
      reset({
        fullName: "",
        phone: "",
        email: "",
        address: "",
        initialDebt: 0,
      });
    }
  }, [customerToEdit, reset, isOpen]);

  const mutation = useMutation({
    mutationFn: (data: FormValues) => {
      if (customerToEdit)
        return customerService.update(customerToEdit.id, data);
      return customerService.create(data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      onClose();
    },
  });

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/50 backdrop-blur-sm animate-fade-in">
      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-xl w-full max-w-md">
        <div className="flex items-center justify-between p-6 border-b dark:border-slate-800">
          <h2 className="text-lg font-bold">
            {customerToEdit ? "Modifier le client" : "Nouveau Client"}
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
            label="Nom complet"
            {...register("fullName")}
            error={errors.fullName?.message}
          />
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
              customerToEdit ? "Dette actuelle (MAD)" : "Dette initiale (MAD)"
            }
            type="number"
            step="0.01"
            min={0}
            {...register("initialDebt")}
            readOnly={!!customerToEdit}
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
