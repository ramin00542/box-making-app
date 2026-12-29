"use client";
export function ConfirmButton({ label, confirmText, className, action }: {
  label: string; confirmText: string; className?: string; action: () => Promise<void>;
}) {
  return (
    <form action={action} onSubmit={(ev) => { if (!window.confirm(confirmText)) ev.preventDefault(); }}>
      <button type="submit" className={className ?? "btn btn-ghost"}>{label}</button>
    </form>
  );
}
