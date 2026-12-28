import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AuthLayout } from "./layouts/AuthLayout";
import { DashboardLayout } from "./layouts/DashboardLayout";
import { ProtectedRoute } from "./components/ProtectedRoute";
import { LoginPage } from "./pages/auth/LoginPage";
import { RegisterPage } from "./pages/auth/RegisterPage";
import { DashboardPage } from "./pages/dashboard/DashboardPage";
import { NotFoundPage } from "./pages/NotFoundPage";
import { ProductsPage } from "./pages/products/ProductsPage";
import { PosPage } from "./pages/pos/PosPage";
import { CustomersPage } from "./pages/customers/CustomersPage";
import { SuppliersPage } from "./pages/suppliers/SuppliersPage";
import { PurchasesPage } from "./pages/purchases/PurchasesPage";
import { useEffect } from "react";
import { useUiStore } from "./stores/ui.store";
import { InvoicesPage } from "./pages/invoices/InvoicesPage";
import { SettingsPage } from "./pages/settings/SettingsPage";
import { ReportsPage } from "./pages/reports/ReportsPage";
import { CategoriesPage } from "./pages/categories/CategoriesPage";
import { InventoryPage } from "./pages/inventory/InventoryPage";

export default function App() {
  const theme = useUiStore((s) => s.theme);

  useEffect(() => {
    document.documentElement.classList.toggle("dark", theme === "dark");

    if (theme === "dark") {
      document.body.classList.add("bg-slate-950", "text-slate-100");
      document.body.classList.remove("bg-slate-50", "text-slate-800");
    } else {
      document.body.classList.add("bg-slate-50", "text-slate-800");
      document.body.classList.remove("bg-slate-950", "text-slate-100");
    }
  }, [theme]);
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<AuthLayout />}>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
        </Route>

        <Route element={<ProtectedRoute />}>
          <Route element={<DashboardLayout />}>
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/products" element={<ProductsPage />} />
            <Route path="/pos" element={<PosPage />} />
            <Route path="/customers" element={<CustomersPage />} />
            <Route path="/suppliers" element={<SuppliersPage />} />
            <Route path="/purchases" element={<PurchasesPage />} />
            <Route path="/invoices" element={<InvoicesPage />} />
            <Route path="/settings" element={<SettingsPage />} />
            <Route path="/reports" element={<ReportsPage />} />
            <Route path="/categories" element={<CategoriesPage />} />
            <Route path="/inventory" element={<InventoryPage />} />
          </Route>
        </Route>

        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </BrowserRouter>
  );
}
