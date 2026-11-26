import { Link } from "react-router-dom";
import { Button } from "../components/ui/Button";

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-4 bg-slate-50 dark:bg-slate-950">
      <h1 className="text-6xl font-bold text-brand-600">404</h1>
      <p className="text-slate-500 dark:text-slate-400">Page introuvable</p>
      <Link to="/dashboard">
        <Button>Retour au tableau de bord</Button>
      </Link>
    </div>
  );
}
