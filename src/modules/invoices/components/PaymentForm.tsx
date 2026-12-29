"use client";
import { useActionState } from "react";
import type { PaymentState } from "../actions";
import { faNumber } from "@/shared/format";

export function PaymentForm({ action, remaining }: {
  action: (prev: PaymentState, formData: FormData) => Promise<PaymentState>;
  remaining: number;
}) {
  const [state, formAction, pending] = useActionState(action, { error: null, ok: false });
  return (
    <form action={formAction} className="payment-form" noValidate>
      <div className="field">
        <label htmlFor="amount">ثبت پرداخت تازه (تومان)</label>
        <input id="amount" name="amount" inputMode="numeric" dir="ltr" className="num-input"
          placeholder={String(remaining)} aria-invalid={!!state.error}
          aria-describedby={state.error ? "amount-error" : "amount-hint"} />
        {!state.error && <p className="field-hint" id="amount-hint">مانده فعلی {faNumber(remaining)} تومان؛ رقم فارسی هم قبول است</p>}
        {state.error && <p className="field-error" id="amount-error" role="alert">{state.error}</p>}
        {state.ok && !state.error && <p className="field-ok" role="status">پرداخت ثبت شد.</p>}
      </div>
      <button type="submit" className="btn btn-primary" disabled={pending}>
        {pending ? "در حال ثبت…" : "ثبت پرداخت"}
      </button>
    </form>
  );
}
