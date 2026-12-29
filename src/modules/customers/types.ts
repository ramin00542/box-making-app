export interface CustomerInput {
  name: string; brand: string | null; mobile: string | null; phone: string | null;
  address: string | null; notes: string | null;
}
export type FieldErrors = Record<string, string>;
export interface CustomerOption { id: string; name: string; brand: string | null }
export function customerDisplayName(c: { name: string; brand: string | null }): string {
  return c.brand ? `${c.name} · ${c.brand}` : c.name;
}
