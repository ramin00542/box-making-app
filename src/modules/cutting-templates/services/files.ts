import { randomUUID } from "node:crypto";
import { mkdir, unlink, writeFile, readFile } from "node:fs/promises";
import path from "node:path";
import { prisma } from "@/core/db";

export const UPLOAD_DIR = path.join(process.cwd(), "uploads");

export async function saveTemplateFile(templateId: string, kind: string, file: File) {
  const ext = (file.name.split(".").pop() ?? "bin").toLowerCase().replace(/[^a-z0-9]/g, "");
  const storedName = `${randomUUID()}.${ext}`;
  await mkdir(UPLOAD_DIR, { recursive: true });
  const bytes = Buffer.from(await file.arrayBuffer());
  await writeFile(path.join(UPLOAD_DIR, storedName), bytes);
  try {
    return await prisma.templateFile.create({
      data: { templateId, kind, originalName: file.name, storedName, mimeType: file.type || "application/octet-stream", sizeBytes: bytes.length },
    });
  } catch (e) {
    await unlink(path.join(UPLOAD_DIR, storedName)).catch(() => {});
    throw e;
  }
}
export async function removeStoredFiles(storedNames: string[]) {
  for (const name of storedNames) {
    await unlink(path.join(UPLOAD_DIR, path.basename(name))).catch(() => {});
  }
}
export async function deleteTemplateFile(fileId: string) {
  const file = await prisma.templateFile.findUnique({ where: { id: fileId } });
  if (!file) return null;
  await prisma.templateFile.delete({ where: { id: fileId } });
  await removeStoredFiles([file.storedName]);
  return file;
}
export async function readStoredFile(storedName: string) {
  return readFile(path.join(UPLOAD_DIR, path.basename(storedName)));
}
