import { NavLink, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Warehouse,
  ShoppingCart,
  Users,
  Truck,
  FileText,
  BarChart3,
  UserCog,
  LogOut,
  Store,
  ChevronLeft,
  PackagePlus,
  Boxes,
  Settings,
  Tags,
} from "lucide-react";
import { useAuthStore } from "../../stores/auth.store";
import { useUiStore } from "../../stores/ui.store";
import { cn } from "../../utils/cn";
import { canManageStock } from "../../utils/stock";

const navItems = [
  { to: "/dashboard", label: "Tableau de bord", icon: LayoutDashboard },
  { to: "/products", label: "Produits", icon: Boxes },
  { to: "/inventory", label: "Stock", icon: Warehouse },
  { to: "/pos", label: "Caisse (POS)", icon: ShoppingCart },
  {
    to: "/categories",
    label: "Catégories",
    icon: Tags,
  },
  { to: "/purchases", label: "Achats", icon: PackagePlus },
  { to: "/customers", label: "Clients", icon: Users },
  { to: "/suppliers", label: "Fournisseurs", icon: Truck },
  { to: "/invoices", label: "Factures", icon: FileText },
  { to: "/reports", label: "Rapports", icon: BarChart3 },
  { to: "/employees", label: "Employés", icon: UserCog },
  { to: "/settings", label: "Paramètres", icon: Settings },
];

export function Sidebar() {
  const { user, logout } = useAuthStore();
  const { sidebarCollapsed, toggleSidebar } = useUiStore();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <aside
      className={cn(
        "relative flex h-screen flex-col border-r border-slate-200 bg-white transition-all duration-300",
        "dark:border-slate-800 dark:bg-slate-900",
        sidebarCollapsed ? "w-18" : "w-64",
      )}
    >
      <div className="flex h-16 items-center gap-3 border-b border-slate-200 px-4 dark:border-slate-800">
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-linear-to-br from-brand-500 to-brand-700 text-white shadow-sm">
          <Store className="h-5 w-5" />
        </div>
        {!sidebarCollapsed && (
          <div className="min-w-0">
            <p className="truncate text-sm font-bold text-slate-900 dark:text-white">
              Agadir BM
            </p>
            <p className="truncate text-xs text-slate-500 dark:text-slate-400">
              {user?.tenantName}
            </p>
          </div>
        )}
      </div>

      <nav className="flex-1 overflow-y-auto p-2 space-y-0.5">
        {navItems
          .filter(
            (item) => item.to !== "/inventory" || canManageStock(user?.role),
          )
          .map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                cn(
                  "group flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors",
                  isActive
                    ? "bg-brand-50 text-brand-700 dark:bg-brand-900/30 dark:text-brand-300"
                    : "text-slate-600 hover:bg-slate-100 dark:text-slate-400 dark:hover:bg-slate-800",
                )
              }
              title={sidebarCollapsed ? label : undefined}
            >
              <Icon className="h-5 w-5 shrink-0" />
              {!sidebarCollapsed && <span className="truncate">{label}</span>}
            </NavLink>
          ))}
      </nav>

      <div className="border-t border-slate-200 p-2 dark:border-slate-800">
        <button
          onClick={handleLogout}
          className="flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium text-red-600 transition-colors hover:bg-red-50 dark:text-red-400 dark:hover:bg-red-900/20"
          title={sidebarCollapsed ? "Déconnexion" : undefined}
        >
          <LogOut className="h-5 w-5 shrink-0" />
          {!sidebarCollapsed && <span>Déconnexion</span>}
        </button>
      </div>

      <button
        onClick={toggleSidebar}
        className="absolute -right-3 top-20 flex h-6 w-6 items-center justify-center rounded-full border border-slate-200 bg-white text-slate-500 shadow-sm hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-400"
        aria-label="Toggle sidebar"
      >
        <ChevronLeft
          className={cn(
            "h-3.5 w-3.5 transition-transform",
            sidebarCollapsed && "rotate-180",
          )}
        />
      </button>
    </aside>
  );
}
