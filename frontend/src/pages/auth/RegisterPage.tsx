import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { AlertCircle, Building2, Lock, Mail, User } from "lucide-react";
import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { authService } from "../../services/auth.service";
import { useAuthStore } from "../../stores/auth.store";
import { AxiosError } from "axios";

const schema = z.object({
  businessName: z.string().min(2, "Nom d'entreprise requis"),
  firstName: z.string().min(2, "Prénom requis"),
  lastName: z.string().min(2, "Nom requis"),
  email: z.string().email("Email invalide"),
  password: z.string().min(8, "8 caractères minimum"),
});

type FormValues = z.infer<typeof schema>;

export function RegisterPage() {
  const navigate = useNavigate();
  const setAuth = useAuthStore((s) => s.setAuth);
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      businessName: "",
      firstName: "",
      lastName: "",
      email: "",
      password: "",
    },
  });

  const onSubmit = async (values: FormValues) => {
    setServerError(null);
    try {
      const auth = await authService.register(values);
      setAuth(auth);
      navigate("/dashboard");
    } catch (err) {
      const error = err as AxiosError<{ message: string }>;
      setServerError(
        error.response?.data?.message || "Inscription impossible.",
      );
    }
  };

  return (
    <div className="w-full max-w-md animate-fade-in">
      <div className="rounded-2xl border border-white/10 bg-white/95 p-8 shadow-2xl backdrop-blur dark:bg-slate-900/95">
        <div className="mb-6 text-center lg:text-left">
          <h2 className="text-2xl font-bold text-slate-900 dark:text-white">
            Créer un compte
          </h2>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
            Enregistrez votre entreprise en 1 minute
          </p>
        </div>

        {serverError && (
          <div className="mb-4 flex items-start gap-2 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700 dark:border-red-900/50 dark:bg-red-900/20 dark:text-red-300">
            <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
            <span>{serverError}</span>
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <Input
            label="Nom de l'entreprise"
            placeholder="Épicerie Al Baraka"
            icon={<Building2 className="h-4 w-4" />}
            error={errors.businessName?.message}
            {...register("businessName")}
          />
          <div className="grid grid-cols-2 gap-3">
            <Input
              label="Prénom"
              placeholder="Ahmed"
              icon={<User className="h-4 w-4" />}
              error={errors.firstName?.message}
              {...register("firstName")}
            />
            <Input
              label="Nom"
              placeholder="El Amrani"
              error={errors.lastName?.message}
              {...register("lastName")}
            />
          </div>
          <Input
            label="Email"
            type="email"
            placeholder="vous@exemple.com"
            icon={<Mail className="h-4 w-4" />}
            error={errors.email?.message}
            {...register("email")}
          />
          <Input
            label="Mot de passe"
            type="password"
            placeholder="••••••••"
            icon={<Lock className="h-4 w-4" />}
            error={errors.password?.message}
            {...register("password")}
          />

          <Button
            type="submit"
            size="lg"
            loading={isSubmitting}
            className="w-full"
          >
            Créer mon espace
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-500 dark:text-slate-400">
          Déjà inscrit ?{" "}
          <Link
            to="/login"
            className="font-semibold text-brand-600 hover:underline dark:text-brand-400"
          >
            Se connecter
          </Link>
        </p>
      </div>
    </div>
  );
}
