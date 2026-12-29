"use client";
import { IconPrint } from "@/shared/icons";
export function PrintButton({ label = "چاپ / ذخیره PDF" }: { label?: string }) {
  return (
    <button type="button" className="btn btn-primary no-print" onClick={() => window.print()}>
      <IconPrint className="icon" /> {label}
    </button>
  );
}
