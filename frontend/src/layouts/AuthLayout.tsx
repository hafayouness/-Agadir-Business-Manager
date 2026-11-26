import { Outlet } from "react-router-dom";
import { Store } from "lucide-react";

export function AuthLayout() {
  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-950">
      {/* Couche de dégradé en dur (indépendante de Tailwind config) */}
      <div
        className="absolute inset-0"
        style={{
          background:
            "radial-gradient(circle at 20% 20%, rgba(37, 99, 235, 0.35), transparent 40%), " +
            "radial-gradient(circle at 80% 80%, rgba(16, 185, 129, 0.18), transparent 40%), " +
            "linear-gradient(135deg, #0f172a 0%, #1e1b4b 50%, #0f172a 100%)",
        }}
      />

      {/* Blobs décoratifs */}
      <div className="pointer-events-none absolute inset-0 overflow-hidden">
        <div className="absolute -left-32 -top-32 h-96 w-96 rounded-full bg-blue-500/20 blur-3xl" />
        <div className="absolute -bottom-32 -right-32 h-96 w-96 rounded-full bg-emerald-500/15 blur-3xl" />
        <div className="absolute left-1/2 top-1/3 h-64 w-64 -translate-x-1/2 rounded-full bg-purple-500/15 blur-3xl" />
      </div>

      <div className="relative z-10 flex min-h-screen">
        {/* Brand panel (gauche) — texte blanc garanti */}
        <div className="hidden w-1/2 flex-col justify-between p-12 lg:flex">
          <div className="flex items-center gap-3 text-white">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-white/10 backdrop-blur border border-white/10">
              <Store className="h-6 w-6" />
            </div>
            <div>
              <p className="text-lg font-bold text-white">
                Agadir Business Manager
              </p>
              <p className="text-xs text-white/60">
                Gestion d'entreprise · Maroc
              </p>
            </div>
          </div>

          <div className="space-y-6 text-white">
            <h1 className="text-4xl font-bold leading-tight text-white">
              Créez votre entreprise
              <br />
              <span className="bg-linear-to-r from-blue-300 to-emerald-300 bg-clip-text text-transparent">
                en toute simplicité.
              </span>
            </h1>
            <p className="max-w-md text-white/70">
              Produits, stock, ventes, achats, clients, factures et rapports —
              tout en un seul endroit. Conçu pour les commerces marocains.
            </p>
            <div className="flex flex-wrap gap-2">
              {["MAD", "Français · العربية", "Multi-tenant", "POS rapide"].map(
                (tag) => (
                  <span
                    key={tag}
                    className="rounded-full border border-white/20 bg-white/5 px-3 py-1 text-xs font-medium text-white/80 backdrop-blur"
                  >
                    {tag}
                  </span>
                ),
              )}
            </div>
          </div>

          <p className="text-xs text-white/40">
            © {new Date().getFullYear()} Agadir Business Manager
          </p>
        </div>

        {/* Form panel (droite) — carte sombre sur fond sombre */}
        <div className="flex w-full items-center justify-center p-6 lg:w-1/2">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
