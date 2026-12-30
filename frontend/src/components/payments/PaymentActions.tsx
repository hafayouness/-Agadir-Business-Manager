import { useRef, useState } from "react";
import type { FormEvent } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { isAxiosError } from "axios";
import { Wallet, X } from "lucide-react";

import { Button } from "../ui/Button";
import { Input } from "../ui/Input";
import { Badge } from "../ui/Badge";

import { paymentService } from "../../services/paymentService";
import { useAuthStore } from "../../stores/auth.store";
import { formatCurrency, formatDate } from "../../utils/format";

import {
  PAYMENT_METHOD_LABELS,
  type PaymentPartyType,
  type PaymentRequest,
  type SettlementMethod,
} from "../../types/payment.types";

interface PaymentActionsProps {
  partyType: PaymentPartyType;
  partyId: string;
  partyName: string;
  totalDebt: number;
}

interface PaymentModalProps extends PaymentActionsProps {
  scope: string;
  onClose: () => void;
}

export function PaymentActions(props: PaymentActionsProps) {
  const user = useAuthStore((state) => state.user);
  const [isOpen, setIsOpen] = useState(false);

  if (!user || !["BUSINESS_OWNER", "MANAGER"].includes(user.role)) {
    return null;
  }

  const scope = `${user.tenantId}:${user.id}:${props.partyType}:${props.partyId}`;

  return (
    <>
      <Button variant="outline" size="sm" onClick={() => setIsOpen(true)}>
        <Wallet className="h-4 w-4" />
        Règlements
      </Button>

      {isOpen && (
        <PaymentModal
          key={scope}
          {...props}
          scope={scope}
          onClose={() => setIsOpen(false)}
        />
      )}
    </>
  );
}

function PaymentModal({
  partyType,
  partyId,
  partyName,
  totalDebt,
  scope,
  onClose,
}: PaymentModalProps) {
  const queryClient = useQueryClient();

  const storageKey = `abm-pending-payment:${scope}`;

  const [pending, setPending] = useState<PaymentRequest | null>(() => {
    try {
      const saved = localStorage.getItem(storageKey);
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });

  const [amount, setAmount] = useState("");
  const [method, setMethod] = useState<SettlementMethod>("CASH");
  const [reference, setReference] = useState("");
  const [note, setNote] = useState("");

  const [page, setPage] = useState(0);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const inFlight = useRef(false);

  const historyKey = ["payment-history", scope];

  const history = useQuery({
    queryKey: [...historyKey, page],
    queryFn: () => paymentService.getHistory(partyType, partyId, page, 10),
  });

  const locked = saving || pending !== null;

  const enteredAmount = Number(pending?.amount ?? amount);

  const validAmount =
    /^\d{1,17}(\.\d{1,2})?$/.test(amount) &&
    Number(amount) > 0 &&
    Number(amount) <= totalDebt;

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();

    if (inFlight.current) return;

    setError("");
    setSuccess("");

    let payload = pending;

    try {
      if (!payload) {
        const existing = localStorage.getItem(storageKey);

        if (existing) {
          setPending(JSON.parse(existing));
          setError("Un règlement est déjà en attente. Veuillez le vérifier.");
          return;
        }

        if (!validAmount) {
          setError("Veuillez saisir un montant valide.");
          return;
        }

        payload = {
          requestId: crypto.randomUUID(),
          amount,
          paymentMethod: method,
          reference: reference.trim() || undefined,
          note: note.trim() || undefined,
        };
      }

      localStorage.setItem(storageKey, JSON.stringify(payload));
      setPending(payload);
    } catch {
      setError("Impossible de sauvegarder la demande de règlement.");
      return;
    }

    inFlight.current = true;
    setSaving(true);

    try {
      await paymentService.create(partyType, partyId, payload);

      localStorage.removeItem(storageKey);
      setPending(null);

      setAmount("");
      setReference("");
      setNote("");
      setPage(0);

      setSuccess("Règlement enregistré avec succès.");

      await Promise.all([
        queryClient.invalidateQueries({
          queryKey: [partyType],
        }),
        queryClient.invalidateQueries({
          queryKey: historyKey,
        }),
        queryClient.invalidateQueries({
          queryKey: ["dashboard-stats"],
        }),
      ]);
    } catch (err) {
      if (isAxiosError<{ message?: string }>(err)) {
        if (err.response?.status === 400) {
          localStorage.removeItem(storageKey);
          setPending(null);

          setError(
            err.response.data?.message ||
              "Règlement refusé. Vérifiez l'historique.",
          );

          void queryClient.invalidateQueries({
            queryKey: [partyType],
          });

          void queryClient.invalidateQueries({
            queryKey: historyKey,
          });
        } else {
          setError(
            "Résultat incertain. Réessayez avec la même demande pour éviter un double paiement.",
          );
        }
      } else {
        setError(
          "Une erreur est survenue. Vérifiez l'historique avant de continuer.",
        );
      }
    } finally {
      inFlight.current = false;
      setSaving(false);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/50 backdrop-blur-sm">
      <div
        role="dialog"
        aria-modal="true"
        aria-label="Gestion des règlements"
        className="w-full max-w-3xl max-h-[90vh] overflow-y-auto rounded-2xl bg-white dark:bg-slate-900 shadow-xl text-left"
      >
        <div className="flex items-center justify-between p-6 border-b dark:border-slate-800">
          <div>
            <h2 className="text-lg font-bold">
              {partyType === "customers"
                ? "Encaissement client"
                : "Règlement fournisseur"}
            </h2>
            <p className="text-sm text-slate-500">{partyName}</p>
          </div>

          <button
            type="button"
            onClick={onClose}
            disabled={saving}
            aria-label="Fermer"
          >
            <X className="h-5 w-5 text-slate-400" />
          </button>
        </div>

        <div className="p-6 space-y-6">
          <div className="rounded-xl bg-slate-50 dark:bg-slate-800 p-4">
            <p className="text-sm text-slate-500">Dette actuelle</p>
            <p className="text-2xl font-bold text-red-600">
              {formatCurrency(totalDebt)}
            </p>
          </div>

          {error && (
            <p role="alert" className="text-sm text-red-600">
              {error}
            </p>
          )}

          {success && (
            <p role="status" className="text-sm text-emerald-600">
              {success}
            </p>
          )}

          {pending && (
            <p className="text-sm text-amber-600">
              Une demande est en attente. Réessayez sans modifier son montant ni
              son identifiant.
            </p>
          )}

          {(totalDebt > 0 || pending) && (
            <form onSubmit={handleSubmit} className="space-y-4">
              <Input
                id="payment-amount"
                label="Montant du règlement (MAD)"
                type="text"
                inputMode="decimal"
                value={pending?.amount ?? amount}
                disabled={locked}
                onChange={(e) => setAmount(e.target.value.replace(",", "."))}
                required
              />

              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={locked || totalDebt <= 0}
                onClick={() => setAmount(totalDebt.toFixed(2))}
              >
                Régler la totalité
              </Button>

              <div className="space-y-2">
                <label
                  htmlFor="settlement-method"
                  className="text-sm font-medium"
                >
                  Mode de règlement
                </label>

                <select
                  id="settlement-method"
                  value={pending?.paymentMethod ?? method}
                  disabled={locked}
                  onChange={(e) =>
                    setMethod(e.target.value as SettlementMethod)
                  }
                  className="w-full h-11 rounded-lg border border-slate-200 px-3 dark:bg-slate-800 dark:border-slate-700"
                >
                  {Object.entries(PAYMENT_METHOD_LABELS).map(
                    ([value, label]) => (
                      <option key={value} value={value}>
                        {label}
                      </option>
                    ),
                  )}
                </select>
              </div>

              <Input
                id="payment-reference"
                label="Référence (facultatif)"
                value={pending?.reference ?? reference}
                maxLength={100}
                disabled={locked}
                onChange={(e) => setReference(e.target.value)}
              />

              <Input
                id="payment-note"
                label="Note (facultatif)"
                value={pending?.note ?? note}
                maxLength={255}
                disabled={locked}
                onChange={(e) => setNote(e.target.value)}
              />

              {!pending && validAmount && (
                <div className="flex justify-between p-3 rounded-lg bg-emerald-50 dark:bg-emerald-900/20 text-emerald-600">
                  <span>Dette restante estimée</span>
                  <strong>{formatCurrency(totalDebt - enteredAmount)}</strong>
                </div>
              )}

              <Button
                type="submit"
                className="w-full"
                loading={saving}
                disabled={!pending && !validAmount}
              >
                {pending
                  ? "Réessayer le règlement"
                  : "Enregistrer le règlement"}
              </Button>
            </form>
          )}

          {totalDebt === 0 && !pending && (
            <Badge tone="success">Dette entièrement réglée</Badge>
          )}

          <div className="border-t dark:border-slate-800 pt-5">
            <h3 className="font-semibold mb-4">Historique des règlements</h3>

            {history.isPending && (
              <p className="text-sm text-slate-500">Chargement...</p>
            )}

            {history.isError && (
              <Button variant="outline" onClick={() => history.refetch()}>
                Réessayer le chargement
              </Button>
            )}

            {history.data?.content.length === 0 && (
              <p className="text-sm text-slate-500">
                Aucun règlement enregistré.
              </p>
            )}

            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead className="text-left bg-slate-50 dark:bg-slate-800">
                  <tr>
                    <th className="p-3">Date</th>
                    <th className="p-3">Mode</th>
                    <th className="p-3">Montant</th>
                    <th className="p-3">Dette après</th>
                  </tr>
                </thead>

                <tbody>
                  {history.data?.content.map((payment) => (
                    <tr
                      key={payment.id}
                      className="border-b dark:border-slate-800"
                    >
                      <td className="p-3">{formatDate(payment.createdAt)}</td>
                      <td className="p-3">
                        {PAYMENT_METHOD_LABELS[payment.paymentMethod]}
                        {payment.reference && (
                          <div className="text-xs text-slate-500">
                            {payment.reference}
                          </div>
                        )}
                      </td>
                      <td className="p-3 font-semibold text-emerald-600">
                        {formatCurrency(payment.amount)}
                      </td>
                      <td className="p-3">
                        {formatCurrency(payment.debtAfter)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {(history.data?.totalPages ?? 0) > 1 && (
              <div className="flex justify-between items-center mt-4">
                <Button
                  variant="outline"
                  size="sm"
                  disabled={page === 0}
                  onClick={() => setPage((p) => p - 1)}
                >
                  Précédent
                </Button>

                <span className="text-sm">
                  {page + 1} / {history.data?.totalPages}
                </span>

                <Button
                  variant="outline"
                  size="sm"
                  disabled={page + 1 >= (history.data?.totalPages ?? 1)}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Suivant
                </Button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
