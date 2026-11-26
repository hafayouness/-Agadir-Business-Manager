export const formatCurrency = (amount: number, currency = "MAD"): string =>
  new Intl.NumberFormat("fr-MA", {
    style: "currency",
    currency,
    minimumFractionDigits: 2,
  }).format(amount);

export const formatNumber = (value: number): string =>
  new Intl.NumberFormat("fr-MA").format(value);

export const formatDate = (date: string | Date): string =>
  new Intl.DateTimeFormat("fr-MA", {
    year: "numeric",
    month: "short",
    day: "2-digit",
  }).format(new Date(date));
