import { useEffect, useState, useRef } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { Save, CheckCircle2, Upload, Image as ImageIcon } from "lucide-react";
import { tenantService } from "../../services/tenant.service";
import { Button } from "../../components/ui/Button";
import { Input } from "../../components/ui/Input";
import { Card } from "../../components/ui/Card";
import { Spinner } from "../../components/ui/Spinner";

const schema = z.object({
  name: z.string().min(2, "Nom requis"),
  address: z.string().optional(),
  phone: z.string().optional(),
  email: z.string().email("Email invalide").optional().or(z.literal("")),
  ice: z.string().optional(),
  rc: z.string().optional(),
  patente: z.string().optional(),
  logoUrl: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export function SettingsPage() {
  const queryClient = useQueryClient();
  const [success, setSuccess] = useState(false);
  const [uploading, setUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const { data: tenant, isLoading } = useQuery({
    queryKey: ["tenant"],
    queryFn: tenantService.getCurrent,
  });

  const {
    register,
    handleSubmit,
    formState: { errors, isDirty },
    reset,
    watch,
    setValue,
  } = useForm<FormValues>({
    resolver: zodResolver(schema) as any,
  });

  useEffect(() => {
    if (tenant) {
      reset({
        name: tenant.name,
        address: tenant.address || "",
        phone: tenant.phone || "",
        email: tenant.email || "",
        ice: tenant.ice || "",
        rc: tenant.rc || "",
        patente: tenant.patente || "",
        logoUrl: tenant.logoUrl || "",
      });
    }
  }, [tenant, reset]);

  const mutation = useMutation({
    mutationFn: tenantService.update,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["tenant"] });
      setSuccess(true);
      reset(undefined, { keepValues: true });
      setTimeout(() => setSuccess(false), 3000);
    },
  });

  const uploadMutation = useMutation({
    mutationFn: tenantService.uploadLogo,
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ["tenant"] });
      setValue("logoUrl", updated.logoUrl || "");
      setSuccess(true);
      setTimeout(() => setSuccess(false), 3000);
    },
  });

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    uploadMutation.mutate(file, {
      onSettled: () => setUploading(false),
    });
  };

  const onSubmit = (values: FormValues) => mutation.mutate(values);

  if (isLoading) return <Spinner />;

  const currentLogo = watch("logoUrl");

  return (
    <div className="max-w-3xl space-y-6 mx-auto py-10">
      <div>
        <h1 className="text-2xl font-bold text-white tracking-tight sm:text-3xl">
          Paramètres de l'entreprise
        </h1>
        <p className="text-sm text-slate-600">
          Ces informations apparaissent sur vos factures PDF.
        </p>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
        <Card className="p-6 space-y-5">
          <Input
            label="Nom de l'entreprise"
            placeholder="Épicerie Al Baraka"
            {...register("name")}
            error={errors.name?.message}
          />

          <div className="space-y-2">
            <label className="block text-sm font-medium text-white">
              Logo de l'entreprise
            </label>
            <div className="flex items-center gap-4">
              <div className="flex h-20 w-20 items-center justify-center rounded-xl border-2 border-dashed border-slate-200 bg-slate-50 overflow-hidden">
                {currentLogo ? (
                  <img
                    src={currentLogo}
                    alt="Logo"
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <ImageIcon className="h-8 w-8 text-slate-300" />
                )}
              </div>

              <div className="flex-1 space-y-2">
                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  className="hidden"
                  onChange={handleFileChange}
                />
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => fileInputRef.current?.click()}
                  loading={uploading || uploadMutation.isPending}
                  className="gap-2"
                >
                  <Upload className="h-4 w-4" /> Téléverser une image
                </Button>

                <Input
                  placeholder="Ou collez une URL : https://..."
                  {...register("logoUrl")}
                />
              </div>
            </div>
            <p className="text-xs text-slate-500">
              Formats acceptés : JPG, PNG, GIF. Taille max : 2 Mo.
            </p>
          </div>

          <Input
            label="Adresse"
            placeholder="123 Rue Mohammed V, Agadir"
            {...register("address")}
          />

          <div className="grid sm:grid-cols-2 gap-4">
            <Input
              label="Téléphone"
              placeholder="0528123456"
              {...register("phone")}
            />
            <Input
              label="Email professionnel"
              type="email"
              placeholder="contact@entreprise.ma"
              {...register("email")}
              error={errors.email?.message}
            />
          </div>

          <div className="border-t border-slate-100 pt-5">
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-4">
              Informations légales
            </p>
            <div className="grid sm:grid-cols-3 gap-4">
              <Input
                label="ICE"
                placeholder="001234567890123"
                {...register("ice")}
              />
              <Input label="RC" placeholder="12345" {...register("rc")} />
              <Input
                label="Patente"
                placeholder="98765432"
                {...register("patente")}
              />
            </div>
          </div>
        </Card>

        <div className="flex items-center justify-between">
          <div>
            {success && (
              <div className="flex items-center gap-2 text-sm text-emerald-700">
                <CheckCircle2 className="h-4 w-4" />
                Modifications enregistrées
              </div>
            )}
          </div>
          <Button
            type="submit"
            loading={mutation.isPending}
            disabled={!isDirty}
            className="gap-2"
          >
            <Save className="h-4 w-4" /> Enregistrer
          </Button>
        </div>
      </form>
    </div>
  );
}
