import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Plus, Search, Trash2, Pencil, Truck } from "lucide-react";
import { supplierService } from "../../services/supplierService";
import { Button } from "../../components/ui/Button";
import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { ConfirmModal } from "../../components/ui/ConfirmModal";
import { formatCurrency } from "../../utils/format";
import { SupplierModal } from "./SupplierModal";
import type { Supplier } from "../../types/supplier.types";
import { PaymentActions } from "../../components/payments/PaymentActions";

export function SuppliersPage() {
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [supplierToEdit, setSupplierToEdit] = useState<Supplier | null>(null);
  const [supplierToDelete, setSupplierToDelete] = useState<Supplier | null>(
    null,
  );
  const [isConfirmOpen, setIsConfirmOpen] = useState(false);
  const [search, setSearch] = useState("");

  const { data: suppliers, isLoading } = useQuery({
    queryKey: ["suppliers"],
    queryFn: supplierService.getAll,
  });

  const deleteMutation = useMutation({
    mutationFn: supplierService.delete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["suppliers"] });
      setIsConfirmOpen(false);
    },
  });

  const filtered = suppliers?.filter((s) =>
    s.companyName.toLowerCase().includes(search.toLowerCase()),
  );

  if (isLoading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            Fournisseurs
          </h1>
          <p className="text-sm text-slate-500">
            Gérez vos fournisseurs et vos dettes.
          </p>
        </div>
        <Button
          onClick={() => {
            setSupplierToEdit(null);
            setIsModalOpen(true);
          }}
          className="gap-2"
        >
          <Plus className="h-4 w-4" /> Nouveau Fournisseur
        </Button>
      </div>

      <Card className="p-6">
        <div className="relative max-w-md mb-6">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
          <input
            placeholder="Rechercher un fournisseur..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full h-10 pl-10 pr-4 rounded-lg border border-slate-200 text-sm focus:border-brand-500 focus:outline-none dark:border-slate-700 dark:bg-slate-900"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50 dark:bg-slate-800/50">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">Entreprise</th>
                <th className="px-6 py-3">Contact</th>
                <th className="px-6 py-3">Dette</th>
                <th className="px-6 py-3 rounded-r-lg text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered?.map((s) => (
                <tr key={s.id} className="border-b dark:border-slate-800">
                  <td className="px-6 py-4 font-medium">{s.companyName}</td>
                  <td className="px-6 py-4 text-slate-500">
                    {s.contactName || "-"}
                  </td>
                  <td className="px-6 py-4">
                    <Badge tone={s.totalDebt > 0 ? "danger" : "success"}>
                      {formatCurrency(s.totalDebt)}
                    </Badge>
                  </td>
                  <td className="px-6 py-4 text-right space-x-2">
                    <PaymentActions
                      partyType="suppliers"
                      partyId={s.id}
                      partyName={s.companyName}
                      totalDebt={s.totalDebt}
                    />
                    <button
                      onClick={() => {
                        setSupplierToEdit(s);
                        setIsModalOpen(true);
                      }}
                      className="text-blue-500 p-2"
                    >
                      <Pencil className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => {
                        setSupplierToDelete(s);
                        setIsConfirmOpen(true);
                      }}
                      className="text-red-500 p-2"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </td>
                </tr>
              ))}
              {filtered?.length === 0 && (
                <tr>
                  <td
                    colSpan={4}
                    className="px-6 py-12 text-center text-slate-500"
                  >
                    <Truck className="h-12 w-12 mx-auto mb-4 text-slate-300" />
                    Aucun fournisseur trouvé.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      <SupplierModal
        isOpen={isModalOpen}
        onClose={() => {
          setIsModalOpen(false);
          setSupplierToEdit(null);
        }}
        supplierToEdit={supplierToEdit}
      />
      <ConfirmModal
        isOpen={isConfirmOpen}
        title="Supprimer ce fournisseur ?"
        message={`Voulez-vous supprimer "${supplierToDelete?.companyName}" ?`}
        onConfirm={() =>
          supplierToDelete && deleteMutation.mutate(supplierToDelete.id)
        }
        onCancel={() => {
          setIsConfirmOpen(false);
          setSupplierToDelete(null);
        }}
        isLoading={deleteMutation.isPending}
      />
    </div>
  );
}
