"use server";
import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { parseInvoiceForm, validatePayment } from "./validation";
import type { FieldErrors } from "./types";
import {
  createInvoice, deleteInvoice, getInvoice, isUniqueNumberError, markInvoicePaid,
  recordPayment, setInvoiceStatus, updateInvoice,
} from "./services/invoices";

export interface InvoiceItemRow { templateId: string; description: string; quantity: string; unitPrice: string }
export interface InvoiceFormState {
  errors: FieldErrors;
  values: Record<string, string>;
  items: InvoiceItemRow[];
}
function snapshot(formData: FormData): { values: Record<string, string>; items: InvoiceItemRow[] } {
  const values: Record<string, string> = {};
  for (const [k, v] of formData.entries()) {
    if (typeof v === "string" && !k.startsWith("item")) values[k] = v;
  }
  const all = (n: string) => formData.getAll(n).map((v) => (typeof v === "string" ? v : ""));
  const descriptions = all("itemDescription");
  const items = descriptions.map((description, i) => ({
    templateId: all("itemTemplateId")[i] ?? "",
    description,
    quantity: all("itemQuantity")[i] ?? "",
    unitPrice: all("itemUnitPrice")[i] ?? "",
  }));
  return { values, items: items.length ? items : [{ templateId: "", description: "", quantity: "", unitPrice: "" }] };
}
function revalidateInvoice(id?: string) {
  revalidatePath("/invoices");
  revalidatePath("/customers");
  revalidatePath("/");
  if (id) revalidatePath(`/invoices/${id}`);
}

export async function createInvoiceAction(_prev: InvoiceFormState, formData: FormData): Promise<InvoiceFormState> {
  const { data, errors } = parseInvoiceForm((n) => formData.get(n), (n) => formData.getAll(n));
  if (Object.keys(errors).length) return { errors, ...snapshot(formData) };
  let id: string;
  try { id = (await createInvoice(data)).id; }
  catch (e) {
    if (isUniqueNumberError(e)) return { errors: { number: "این شماره قبلاً برای سند دیگری ثبت شده است." }, ...snapshot(formData) };
    throw e;
  }
  revalidateInvoice();
  redirect(`/invoices/${id}`);
}
export async function updateInvoiceAction(id: string, _prev: InvoiceFormState, formData: FormData): Promise<InvoiceFormState> {
  const { data, errors } = parseInvoiceForm((n) => formData.get(n), (n) => formData.getAll(n));
  if (Object.keys(errors).length) return { errors, ...snapshot(formData) };
  try { await updateInvoice(id, data); }
  catch (e) {
    if (isUniqueNumberError(e)) return { errors: { number: "این شماره قبلاً برای سند دیگری ثبت شده است." }, ...snapshot(formData) };
    throw e;
  }
  revalidateInvoice(id);
  redirect(`/invoices/${id}`);
}
export async function deleteInvoiceAction(id: string) {
  await deleteInvoice(id);
  revalidateInvoice();
  redirect("/invoices");
}

export interface PaymentState { error: string | null; ok: boolean }
export async function recordPaymentAction(id: string, _prev: PaymentState, formData: FormData): Promise<PaymentState> {
  const inv = await getInvoice(id);
  if (!inv) return { error: "فاکتور پیدا نشد.", ok: false };
  const remaining = Math.max(0, inv.total - inv.paidAmount);
  const { amount, error } = validatePayment(String(formData.get("amount") ?? ""), remaining);
  if (error) return { error, ok: false };
  await recordPayment(id, amount);
  revalidateInvoice(id);
  return { error: null, ok: true };
}
export async function markPaidAction(id: string) {
  await markInvoicePaid(id);
  revalidateInvoice(id);
}
export async function setStatusAction(id: string, choice: "draft" | "issued" | "cancelled") {
  await setInvoiceStatus(id, choice);
  revalidateInvoice(id);
}
