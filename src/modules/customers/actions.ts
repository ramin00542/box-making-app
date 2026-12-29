"use server";
import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { parseCustomerForm } from "./validation";
import type { FieldErrors } from "./types";
import { createCustomer, deleteCustomer, updateCustomer } from "./services/customers";

export interface CustomerFormState { errors: FieldErrors; values: Record<string, string> }
function snapshot(formData: FormData): Record<string, string> {
  const out: Record<string, string> = {};
  for (const [k, v] of formData.entries()) if (typeof v === "string") out[k] = v;
  return out;
}
export async function createCustomerAction(_prev: CustomerFormState, formData: FormData): Promise<CustomerFormState> {
  const { data, errors } = parseCustomerForm((n) => formData.get(n));
  if (Object.keys(errors).length) return { errors, values: snapshot(formData) };
  const c = await createCustomer(data);
  revalidatePath("/customers"); revalidatePath("/");
  redirect(`/customers/${c.id}`);
}
export async function updateCustomerAction(id: string, _prev: CustomerFormState, formData: FormData): Promise<CustomerFormState> {
  const { data, errors } = parseCustomerForm((n) => formData.get(n));
  if (Object.keys(errors).length) return { errors, values: snapshot(formData) };
  await updateCustomer(id, data);
  revalidatePath("/customers"); revalidatePath(`/customers/${id}`); revalidatePath("/templates");
  redirect(`/customers/${id}`);
}
export async function deleteCustomerAction(id: string) {
  await deleteCustomer(id);
  revalidatePath("/customers"); revalidatePath("/templates"); revalidatePath("/");
  redirect("/customers");
}
