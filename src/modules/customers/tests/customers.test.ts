import { describe, expect, it } from "vitest";
import { normalizePhone, parseCustomerForm } from "../validation";
import { buildCustomerSearchWhere } from "../services/customers";

function form(values: Record<string, string>) {
  return (name: string) => values[name] ?? null;
}
describe("parseCustomerForm", () => {
  it("accepts a valid customer and normalizes Persian-digit phones", () => {
    const { data, errors } = parseCustomerForm(form({
      name: "شیرینی‌سرای نمونه", brand: "شیرینی نمونه",
      mobile: "۰۹۱۲ ۳۴۵ ۶۷۸۹", phone: "۰۲۱-۲۲۳۳۴۴۵۵",
    }));
    expect(errors).toEqual({});
    expect(data.mobile).toBe("09123456789");
    expect(data.phone).toBe("02122334455");
  });
  it("converts +98 mobile to local form", () => {
    const { data, errors } = parseCustomerForm(form({ name: "x", mobile: "+98 912 345 6789" }));
    expect(errors).toEqual({});
    expect(data.mobile).toBe("09123456789");
  });
  it("reports Persian errors for missing name and bad phones", () => {
    const { errors } = parseCustomerForm(form({ name: "", mobile: "123", phone: "abc" }));
    expect(errors.name).toBeTruthy();
    expect(errors.mobile).toBeTruthy();
    expect(errors.phone).toBeTruthy();
  });
  it("empty optional fields become null", () => {
    const { data, errors } = parseCustomerForm(form({ name: "فقط نام" }));
    expect(errors).toEqual({});
    expect(data.brand).toBeNull();
    expect(data.mobile).toBeNull();
  });
});
describe("normalizePhone", () => {
  it("strips separators and converts digits", () => {
    expect(normalizePhone("(۰۹۱۲) ۳۴۵-۶۷۸۹")).toBe("09123456789");
  });
});
describe("buildCustomerSearchWhere", () => {
  it("searches name/brand/address and phone digits", () => {
    const where = buildCustomerSearchWhere("0912") as { OR: unknown[] };
    expect(where.OR.length).toBe(5);
    const byName = buildCustomerSearchWhere("شیرینی") as { OR: unknown[] };
    expect(byName.OR.length).toBe(3);
  });
  it("empty query gives empty where", () => {
    expect(buildCustomerSearchWhere("")).toEqual({});
    expect(buildCustomerSearchWhere(undefined)).toEqual({});
  });
});
