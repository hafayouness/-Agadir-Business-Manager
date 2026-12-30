import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { Plus, Search, Trash2, Pencil, User } from "lucide-react";
import { customerService } from "../../services/customerService";
import { Button } from "../../components/ui/Button";
import { Card } from "../../components/ui/Card";
import { Badge } from "../../components/ui/Badge";
import { Spinner } from "../../components/ui/Spinner";
import { ConfirmModal } from "../../components/ui/ConfirmModal";
import { formatCurrency } from "../../utils/format";
import { CustomerModal } from "./CustomerModal";
import type { Customer } from "../../types/customer.types";
import { PaymentActions } from "../../components/payments/PaymentActions";

export function CustomersPage() {
  const queryClient = useQueryClient();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [customerToEdit, setCustomerToEdit] = useState<Customer | null>(null);
  const [customerToDelete, setCustomerToDelete] = useState<Customer | null>(
    null,
  );
  const [isConfirmOpen, setIsConfirmOpen] = useState(false);
  const [search, setSearch] = useState("");

  const { data: customers, isLoading } = useQuery({
    queryKey: ["customers"],
    queryFn: customerService.getAll,
  });

  const deleteMutation = useMutation({
    mutationFn: customerService.delete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      setIsConfirmOpen(false);
    },
  });

  const filtered = customers?.filter((c) =>
    c.fullName.toLowerCase().includes(search.toLowerCase()),
  );

  if (isLoading) return <Spinner />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">
            Clients
          </h1>
          <p className="text-sm text-slate-500">
            Gérez vos clients et leurs dettes.
          </p>
        </div>
        <Button
          onClick={() => {
            setCustomerToEdit(null);
            setIsModalOpen(true);
          }}
          className="gap-2"
        >
          <Plus className="h-4 w-4" /> Nouveau Client
        </Button>
      </div>

      <Card className="p-6">
        <div className="relative max-w-md mb-6">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
          <input
            placeholder="Rechercher un client..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full h-10 pl-10 pr-4 rounded-lg border border-slate-200 text-sm focus:border-brand-500 focus:outline-none dark:border-slate-700 dark:bg-slate-900"
          />
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-sm text-left">
            <thead className="text-xs text-slate-500 uppercase bg-slate-50 dark:bg-slate-800/50">
              <tr>
                <th className="px-6 py-3 rounded-l-lg">Client</th>
                <th className="px-6 py-3">Téléphone</th>
                <th className="px-6 py-3">Dette</th>
                <th className="px-6 py-3 rounded-r-lg text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered?.map((c) => (
                <tr key={c.id} className="border-b dark:border-slate-800">
                  <td className="px-6 py-4 font-medium">{c.fullName}</td>
                  <td className="px-6 py-4 text-slate-500">{c.phone || "-"}</td>
                  <td className="px-6 py-4">
                    <Badge tone={c.totalDebt > 0 ? "danger" : "success"}>
                      {formatCurrency(c.totalDebt)}
                    </Badge>
                  </td>
                  <td className="px-6 py-4 text-right space-x-2">
                    <PaymentActions
                      partyType="customers"
                      partyId={c.id}
                      partyName={c.fullName}
                      totalDebt={c.totalDebt}
                    />
                    <button
                      onClick={() => {
                        setCustomerToEdit(c);
                        setIsModalOpen(true);
                      }}
                      className="text-blue-500 p-2"
                    >
                      <Pencil className="h-4 w-4" />
                    </button>
                    <button
                      onClick={() => {
                        setCustomerToDelete(c);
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
                    <User className="h-12 w-12 mx-auto mb-4 text-slate-300" />
                    Aucun client trouvé.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </Card>

      <CustomerModal
        isOpen={isModalOpen}
        onClose={() => {
          setIsModalOpen(false);
          setCustomerToEdit(null);
        }}
        customerToEdit={customerToEdit}
      />
      <ConfirmModal
        isOpen={isConfirmOpen}
        title="Supprimer ce client ?"
        message={`Voulez-vous supprimer "${customerToDelete?.fullName}" ?`}
        onConfirm={() =>
          customerToDelete && deleteMutation.mutate(customerToDelete.id)
        }
        onCancel={() => {
          setIsConfirmOpen(false);
          setCustomerToDelete(null);
        }}
        isLoading={deleteMutation.isPending}
      />
    </div>
  );
}
