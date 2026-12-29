"use server";
import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { parseTemplateForm, validateUpload } from "./validation";
import type { FieldErrors } from "./types";
import { archiveTemplate, createTemplate, deleteTemplate, isUniqueCodeError, updateTemplate } from "./services/templates";
import { deleteTemplateFile, removeStoredFiles, saveTemplateFile } from "./services/files";

export interface FormState { errors: FieldErrors; values: Record<string, string> }
function snapshot(formData: FormData): Record<string, string> {
  const out: Record<string, string> = {};
  for (const [k, v] of formData.entries()) if (typeof v === "string") out[k] = v;
  return out;
}

export async function createTemplateAction(_prev: FormState, formData: FormData): Promise<FormState> {
  const { data, errors } = parseTemplateForm((n) => formData.get(n));
  if (Object.keys(errors).length) return { errors, values: snapshot(formData) };
  let id: string;
  try { id = (await createTemplate(data)).id; }
  catch (e) {
    if (isUniqueCodeError(e)) return { errors: { code: "این کد قبلاً برای قالب دیگری ثبت شده است." }, values: snapshot(formData) };
    throw e;
  }
  revalidatePath("/templates");
  redirect(`/templates/${id}`);
}

export async function updateTemplateAction(id: string, _prev: FormState, formData: FormData): Promise<FormState> {
  const { data, errors } = parseTemplateForm((n) => formData.get(n));
  if (Object.keys(errors).length) return { errors, values: snapshot(formData) };
  try { await updateTemplate(id, data); }
  catch (e) {
    if (isUniqueCodeError(e)) return { errors: { code: "این کد قبلاً برای قالب دیگری ثبت شده است." }, values: snapshot(formData) };
    throw e;
  }
  revalidatePath("/templates"); revalidatePath(`/templates/${id}`);
  redirect(`/templates/${id}`);
}

export async function archiveTemplateAction(id: string) {
  await archiveTemplate(id);
  revalidatePath("/templates"); revalidatePath(`/templates/${id}`);
}
export async function deleteTemplateAction(id: string) {
  const files = await deleteTemplate(id);
  await removeStoredFiles(files.map((f) => f.storedName));
  revalidatePath("/templates");
  redirect("/templates");
}

export interface UploadState { error: string | null; ok: boolean }
export async function uploadFileAction(templateId: string, _prev: UploadState, formData: FormData): Promise<UploadState> {
  const kind = String(formData.get("kind") ?? "");
  const file = formData.get("file");
  if (!(file instanceof File)) return { error: "فایلی انتخاب نشده است.", ok: false };
  const error = validateUpload(kind, file.name, file.size);
  if (error) return { error, ok: false };
  await saveTemplateFile(templateId, kind, file);
  revalidatePath(`/templates/${templateId}`); revalidatePath("/templates");
  return { error: null, ok: true };
}
export async function deleteFileAction(templateId: string, fileId: string) {
  await deleteTemplateFile(fileId);
  revalidatePath(`/templates/${templateId}`); revalidatePath("/templates");
}
