import { describe, expect, it } from "vitest";
import { normalizeNumberText, parseTemplateForm, validateUpload } from "../validation";
import { buildSearchWhere } from "../services/templates";

function form(values: Record<string, string>) {
  return (name: string) => values[name] ?? null;
}
describe("parseTemplateForm", () => {
  it("accepts a valid template with Persian digits", () => {
    const { data, errors } = parseTemplateForm(form({ code: "D-1024", name: "جعبه شیرینی", boxType: "درب‌دار", status: "active", lengthMm: "۲۰۰", widthMm: "۱۵۰٫۵", perSheet: "۴", madeCost: "۸۵۰٬۰۰۰" }));
    expect(errors).toEqual({});
    expect(data.lengthMm).toBe(200);
    expect(data.widthMm).toBe(150.5);
    expect(data.perSheet).toBe(4);
    expect(data.madeCost).toBe(850000);
  });
  it("reports Persian inline errors for missing/invalid fields", () => {
    const { errors } = parseTemplateForm(form({ code: "کد فارسی", name: "", boxType: "نامعتبر", lengthMm: "-5", perSheet: "2.5" }));
    expect(errors.code).toBeTruthy();
    expect(errors.name).toBeTruthy();
    expect(errors.boxType).toBeTruthy();
    expect(errors.lengthMm).toBeTruthy();
    expect(errors.perSheet).toBeTruthy();
  });
  it("rejects zero dimensions", () => {
    const { errors } = parseTemplateForm(form({ code: "A1", name: "x", boxType: "کشویی", heightMm: "0" }));
    expect(errors.heightMm).toBeTruthy();
  });
});
describe("normalizeNumberText", () => {
  it("converts Persian digits and separators", () => {
    expect(normalizeNumberText("۱٬۲۵۰٫۵")).toBe("1250.5");
  });
});
describe("validateUpload", () => {
  it("accepts photo and drawing types", () => {
    expect(validateUpload("photo", "a.JPG", 1000)).toBeNull();
    expect(validateUpload("drawing", "die.dxf", 1000)).toBeNull();
    expect(validateUpload("drawing", "die.pdf", 1000)).toBeNull();
  });
  it("rejects wrong type and oversize", () => {
    expect(validateUpload("photo", "a.pdf", 1000)).toBeTruthy();
    expect(validateUpload("drawing", "a.exe", 1000)).toBeTruthy();
    expect(validateUpload("photo", "a.png", 11 * 1024 * 1024)).toBeTruthy();
    expect(validateUpload("photo", "a.png", 0)).toBeTruthy();
  });
});
describe("buildSearchWhere", () => {
  it("searches text fields and dimension pair", () => {
    const where = buildSearchWhere({ q: "200x150", status: "active" }) as { status: string; OR: unknown[] };
    expect(where.status).toBe("active");
    expect(where.OR.length).toBeGreaterThan(5);
  });
  it("empty filter gives empty where", () => {
    expect(buildSearchWhere({})).toEqual({});
  });
});
