"use client";
import { useActionState } from "react";
import { uploadFileAction, type UploadState } from "../actions";
export function UploadForm({ templateId, kind, label, accept }: { templateId: string; kind: string; label: string; accept: string }) {
  const [state, formAction, pending] = useActionState(uploadFileAction.bind(null, templateId), { error: null, ok: false } as UploadState);
  return (
    <form action={formAction} className="upload-form">
      <input type="hidden" name="kind" value={kind} />
      <label htmlFor={`file-${kind}`}>{label}</label>
      <div className="upload-row">
        <input id={`file-${kind}`} name="file" type="file" accept={accept} required />
        <button type="submit" className="btn btn-secondary" disabled={pending}>{pending ? "در حال ارسال…" : "آپلود"}</button>
      </div>
      {state.error && <p className="field-error" role="alert">{state.error}</p>}
      {state.ok && !state.error && <p className="field-ok" aria-live="polite">فایل اضافه شد.</p>}
    </form>
  );
}
