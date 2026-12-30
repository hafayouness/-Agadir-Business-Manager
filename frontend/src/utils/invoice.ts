import { saleService } from "../services/saleService";

import type { PaymentMethod, SaleResponse } from "../types/sale.types";

export const SALE_PAYMENT_LABELS: Record<PaymentMethod, string> = {
  CASH: "Espèces",
  CARD: "Carte bancaire",
  CREDIT: "Crédit",
};

export function getRemainingAtSale(sale: SaleResponse): number {
  return Math.max(
    0,
    Math.round((sale.totalAmount - sale.paidAmount) * 100) / 100,
  );
}

export async function downloadInvoiceFile(
  saleId: string,
  invoiceNumber: string,
): Promise<void> {
  const blob = await saleService.downloadInvoice(saleId);

  const url = URL.createObjectURL(blob);

  const link = document.createElement("a");

  link.href = url;
  link.download = `facture_${invoiceNumber}.pdf`;

  document.body.appendChild(link);
  link.click();
  link.remove();

  window.setTimeout(() => {
    URL.revokeObjectURL(url);
  }, 1000);
}
