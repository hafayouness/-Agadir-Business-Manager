import { useEffect, useState } from "react";

import {
  Search,
  ShoppingCart,
  Trash2,
  Plus,
  Minus,
  CreditCard,
  Banknote,
} from "lucide-react";
import { productService } from "../../services/productService";
import { saleService } from "../../services/saleService";
import { Button } from "../../components/ui/Button";
import { formatCurrency } from "../../utils/format";
import type { CartItem, PaymentMethod } from "../../types/sale.types";
import { ReceiptModal } from "./ReceiptModal";
import { useQuery, useQueryClient } from "@tanstack/react-query";

import { customerService } from "../../services/customerService";
import { useAuthStore } from "../../stores/auth.store";

export function PosPage() {
  const queryClient = useQueryClient();
  const { data: products } = useQuery({
    queryKey: ["products"],
    queryFn: productService.getAll,
  });

  const [search, setSearch] = useState("");
  const [cart, setCart] = useState<CartItem[]>([]);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>("CASH");
  const [paidAmount, setPaidAmount] = useState<number>(0);
  const [receiptData, setReceiptData] = useState<any>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [customerId, setCustomerId] = useState("");

  const user = useAuthStore((state) => state.user);
  const { data: customers, isLoading: loadingCustomers } = useQuery({
    queryKey: ["customers", user?.tenantId, user?.id],
    queryFn: customerService.getAll,
    enabled: paymentMethod === "CREDIT" && !!user,
  });

  const selectedCustomer = customers?.find(
    (customer) => customer.id === customerId,
  );

  const filteredProducts = products?.filter(
    (p) =>
      p.name.toLowerCase().includes(search.toLowerCase()) && p.currentStock > 0,
  );

  const totalCents = cart.reduce(
    (sum, item) => sum + Math.round(item.price * 100) * item.quantity,
    0,
  );

  const total = totalCents / 100;

  const change =
    paymentMethod === "CASH"
      ? Math.max(0, Math.round((paidAmount - total) * 100) / 100)
      : 0;

  const remainingDebt =
    paymentMethod === "CREDIT"
      ? Math.max(0, Math.round((total - paidAmount) * 100) / 100)
      : 0;

  const validPaidAmount =
    Number.isFinite(paidAmount) &&
    paidAmount >= 0 &&
    Math.abs(paidAmount * 100 - Math.round(paidAmount * 100)) < 0.000001;

  const canCheckout =
    cart.length > 0 &&
    Number.isSafeInteger(totalCents) &&
    (paymentMethod === "CARD" ||
      (paymentMethod === "CASH" && validPaidAmount && paidAmount >= total) ||
      (paymentMethod === "CREDIT" &&
        validPaidAmount &&
        !!selectedCustomer &&
        paidAmount <= total));

  useEffect(() => {
    if (paymentMethod !== "CREDIT") {
      setPaidAmount(total);
    }
  }, [total, paymentMethod]);

  const addToCart = (product: any) => {
    setCart((prev) => {
      const existing = prev.find((item) => item.productId === product.id);
      if (existing) {
        if (existing.quantity >= product.currentStock) return prev;
        return prev.map((item) =>
          item.productId === product.id
            ? { ...item, quantity: item.quantity + 1 }
            : item,
        );
      }
      return [
        ...prev,
        {
          productId: product.id,
          name: product.name,
          price: product.sellingPrice,
          quantity: 1,
          stock: product.currentStock,
        },
      ];
    });
  };

  const updateQuantity = (id: string, delta: number) => {
    setCart((prev) =>
      prev.map((item) => {
        if (item.productId === id) {
          const newQ = item.quantity + delta;
          if (newQ > 0 && newQ <= item.stock)
            return { ...item, quantity: newQ };
        }
        return item;
      }),
    );
  };

  const removeFromCart = (id: string) =>
    setCart((prev) => prev.filter((item) => item.productId !== id));

  const handleCheckout = async () => {
    if (!canCheckout || isSubmitting) return;

    setIsSubmitting(true);

    try {
      const sale = await saleService.create({
        ...(paymentMethod === "CREDIT" ? { customerId } : {}),

        items: cart.map((item) => ({
          productId: item.productId,
          quantity: item.quantity,
        })),

        paymentMethod,

        paidAmount: paymentMethod === "CARD" ? total : paidAmount,
      });

      setReceiptData(sale);

      setCart([]);
      setPaidAmount(0);
      setCustomerId("");
      setPaymentMethod("CASH");

      await Promise.all(
        [
          "products",
          "customers",
          "sales",
          "stock-movements",
          "stock-alerts",
          "dashboard-stats",
          "dashboard-chart",
          "report-stock-value",
          "report-top-products",
        ].map((key) =>
          queryClient.invalidateQueries({
            queryKey: [key],
          }),
        ),
      );
    } catch (e: any) {
      alert(e.response?.data?.message || "Impossible d'enregistrer la vente.");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="flex h-[calc(100vh-8rem)] gap-6">
      <div className="flex-1 flex flex-col bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div className="p-4 border-b border-slate-200 dark:border-slate-800">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-5 w-5 text-slate-400" />
            <input
              autoFocus
              placeholder="Scanner ou rechercher un produit..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full h-12 pl-10 pr-4 rounded-xl border border-slate-200 bg-slate-50 text-lg focus:border-brand-500 focus:outline-none dark:border-slate-700 dark:bg-slate-800"
            />
          </div>
        </div>
        <div className="flex-1 overflow-y-auto p-4 grid grid-cols-2 lg:grid-cols-3 gap-4">
          {filteredProducts?.map((product) => (
            <button
              key={product.id}
              onClick={() => addToCart(product)}
              className="flex flex-col items-start p-4 rounded-xl border border-slate-200 hover:border-brand-500 hover:shadow-md transition-all dark:border-slate-700"
            >
              <span className="font-semibold text-slate-900 dark:text-white text-left">
                {product.name}
              </span>
              <span className="text-brand-600 font-bold mt-1">
                {formatCurrency(product.sellingPrice)}
              </span>
              <span className="text-xs text-slate-500 mt-2">
                Stock: {product.currentStock}
              </span>
            </button>
          ))}
        </div>
      </div>

      <div className="w-100 flex flex-col bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-card">
        <div className="p-4 border-b border-slate-200 dark:border-slate-800 flex items-center gap-2">
          <ShoppingCart className="h-5 w-5 text-brand-600" />
          <h2 className="font-bold text-lg">Panier ({cart.length})</h2>
        </div>
        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {cart.map((item) => (
            <div
              key={item.productId}
              className="flex items-center justify-between gap-3 bg-slate-50 dark:bg-slate-800/50 p-3 rounded-lg"
            >
              <div className="flex-1 min-w-0">
                <p className="font-medium text-sm truncate">{item.name}</p>
                <p className="text-xs text-slate-500">
                  {formatCurrency(item.price)}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => updateQuantity(item.productId, -1)}
                  className="p-1 bg-white rounded border"
                >
                  <Minus className="h-3 w-3" />
                </button>
                <span className="w-6 text-center font-semibold text-sm">
                  {item.quantity}
                </span>
                <button
                  onClick={() => updateQuantity(item.productId, 1)}
                  className="p-1 bg-white rounded border"
                >
                  <Plus className="h-3 w-3" />
                </button>
              </div>
              <button
                onClick={() => removeFromCart(item.productId)}
                className="text-red-400 hover:text-red-600"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
          ))}
          {cart.length === 0 && (
            <p className="text-center text-slate-400 text-sm mt-10">
              Panier vide
            </p>
          )}
        </div>
        <div className="p-4 border-t border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-800/50 space-y-3">
          <div className="flex justify-between text-lg font-bold">
            <span>Total</span>
            <span className="text-brand-600">{formatCurrency(total)}</span>
          </div>
          <div className="grid grid-cols-3 gap-2">
            <button
              onClick={() => setPaymentMethod("CASH")}
              className={`flex items-center justify-center gap-2 p-2 rounded-lg border text-sm font-medium ${paymentMethod === "CASH" ? "border-brand-500 bg-brand-50 text-brand-700" : "border-slate-200"}`}
            >
              <Banknote className="h-4 w-4" /> Espèces
            </button>
            <button
              onClick={() => setPaymentMethod("CARD")}
              className={`flex items-center justify-center gap-2 p-2 rounded-lg border text-sm font-medium ${paymentMethod === "CARD" ? "border-brand-500 bg-brand-50 text-brand-700" : "border-slate-200"}`}
            >
              <CreditCard className="h-4 w-4" /> Carte
            </button>
            <button
              type="button"
              onClick={() => {
                if (paymentMethod !== "CREDIT") {
                  setPaymentMethod("CREDIT");
                  setPaidAmount(0);
                }
              }}
              className={`flex items-center justify-center gap-2 p-2 rounded-lg border text-sm font-medium ${
                paymentMethod === "CREDIT"
                  ? "border-brand-500 bg-brand-50 text-brand-700"
                  : "border-slate-200 dark:border-slate-700"
              }`}
            >
              Crédit
            </button>
          </div>

          {paymentMethod === "CASH" && (
            <div>
              <label className="text-xs font-medium text-slate-500 mb-1 block">
                Montant reçu (MAD)
              </label>

              <input
                type="number"
                value={paidAmount || ""}
                onChange={(e) => setPaidAmount(Number(e.target.value))}
                className="w-full h-10 px-3 rounded-lg border border-slate-200 font-bold text-lg focus:border-brand-500 focus:outline-none"
              />
              {paidAmount > 0 && (
                <div className="flex justify-between text-sm mt-1">
                  <span className="text-slate-500">Monnaie à rendre :</span>
                  <span
                    className={`font-bold ${change < 0 ? "text-red-500" : "text-emerald-600"}`}
                  >
                    {formatCurrency(Math.max(0, change))}
                  </span>
                </div>
              )}
            </div>
          )}

          <Button
            size="lg"
            className="w-full"
            disabled={!canCheckout}
            loading={isSubmitting}
            onClick={handleCheckout}
          >
            {paymentMethod === "CREDIT"
              ? "Valider la vente à crédit"
              : "Valider la vente"}
          </Button>
        </div>
      </div>
      {receiptData && (
        <ReceiptModal sale={receiptData} onClose={() => setReceiptData(null)} />
      )}
      {paymentMethod === "CREDIT" && (
        <div className="space-y-3">
          <div>
            <label className="block text-sm font-medium mb-2">
              Sélectionner un client
            </label>

            <select
              value={customerId}
              onChange={(e) => setCustomerId(e.target.value)}
              disabled={loadingCustomers || isSubmitting}
              className="w-full h-11 rounded-lg border border-slate-200 px-3 dark:bg-slate-900 dark:border-slate-700"
            >
              <option value="">
                {loadingCustomers ? "Chargement..." : "-- Choisir un client --"}
              </option>

              {customers?.map((customer) => (
                <option key={customer.id} value={customer.id}>
                  {customer.fullName}
                </option>
              ))}
            </select>
          </div>

          {selectedCustomer && (
            <div className="rounded-lg bg-amber-50 dark:bg-amber-900/20 p-3">
              <p className="text-sm text-amber-600">Dette actuelle</p>

              <p className="font-bold text-amber-700">
                {formatCurrency(selectedCustomer.totalDebt)}
              </p>
            </div>
          )}

          <div>
            <label className="block text-sm font-medium mb-2">
              Montant reçu (MAD)
            </label>

            <input
              type="number"
              min={0}
              max={total}
              step="0.01"
              value={paidAmount}
              disabled={isSubmitting}
              onChange={(e) => setPaidAmount(Number(e.target.value))}
              className="w-full h-11 rounded-lg border border-slate-200 px-3 dark:bg-slate-900 dark:border-slate-700"
            />

            {!validPaidAmount || paidAmount > total ? (
              <p className="text-xs mt-1 text-red-600">
                Veuillez saisir un montant valide.
              </p>
            ) : null}
          </div>

          <div className="p-3 rounded-lg bg-red-50 dark:bg-red-900/20 space-y-2">
            <div className="flex justify-between text-sm">
              <span>Nouvelle dette</span>

              <strong className="text-red-600">
                {formatCurrency(remainingDebt)}
              </strong>
            </div>

            {selectedCustomer && (
              <div className="flex justify-between border-t pt-2 text-sm">
                <span>Dette totale estimée</span>

                <strong className="text-red-600">
                  {formatCurrency(selectedCustomer.totalDebt + remainingDebt)}
                </strong>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
