import type { ReactNode } from "react";

type Tone = "error" | "success" | "info";

const TONE_CLASSES: Record<Tone, string> = {
  error: "bg-red-50 text-red-700 border-red-200",
  success: "bg-emerald-50 text-emerald-700 border-emerald-200",
  info: "bg-brand-50 text-brand-700 border-brand-200"
};

export function Alert({ tone = "info", children }: { tone?: Tone; children: ReactNode }) {
  return <div className={`rounded-lg border px-4 py-3 text-sm ${TONE_CLASSES[tone]}`}>{children}</div>;
}
