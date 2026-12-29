import { prisma } from "@/core/db";
import { readStoredFile } from "@/modules/cutting-templates/services/files";
export const dynamic = "force-dynamic";
export async function GET(_req: Request, { params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const file = await prisma.templateFile.findUnique({ where: { id } });
  if (!file) return new Response("فایل پیدا نشد", { status: 404 });
  let bytes: Buffer;
  try { bytes = await readStoredFile(file.storedName); }
  catch { return new Response("فایل روی دیسک پیدا نشد", { status: 404 }); }
  const inline = file.kind === "photo" || file.mimeType === "application/pdf";
  const safeName = encodeURIComponent(file.originalName);
  return new Response(new Uint8Array(bytes), {
    headers: {
      "Content-Type": file.mimeType,
      "Content-Length": String(bytes.length),
      "Content-Disposition": `${inline ? "inline" : "attachment"}; filename*=UTF-8''${safeName}`,
      "X-Content-Type-Options": "nosniff",
      "Cache-Control": "private, max-age=3600",
    },
  });
}
