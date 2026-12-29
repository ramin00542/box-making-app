import { describe, expect, it } from "vitest";
import { computeTotals, deriveStatus, invoiceRemaining } from "../types";
import { normalizeMoneyText, parseInvoiceForm, validatePayment } from "../validation";
import { buildInvoiceSearchWhere } from "../services/invoices";

function form(values: Record<string, string>, arrays: Record<string, string[]> = {}) {
  return {
    get: (name: string) => values[name] ?? null,
    getAll: (name: string) => arrays[name] ?? [],
  };
}
const oneItem = {
  itemDescription: ["جعبه شیرینی"], itemQuantity: ["۱٬۰۰۰"],
  itemUnitPrice: ["۸۵۰۰"], itemTemplateId: ["tpl1"],
};

describe("computeTotals / deriveStatus", () => {
  it("computes subtotal, total after discount and remaining", () => {
    const t = computeTotals(
      [{ quantity: 1000, unitPrice: 8500 }, { quantity: 10, unitPrice: 50000 }],
      500000, 4000000,
    );
    expect(t).toEqual({ subtotal: 9000000, total: 8500000, remaining: 4500000 });
  });
  it("remaining never goes negative", () => {
    expect(invoiceRemaining({ total: 100, paidAmount: 150 })).toBe(0);
  });
  it("derives paid/partial/issued from amounts, keeps draft/cancelled", () => {
    expect(deriveStatus("issued", 100, 100)).toBe("paid");
    expect(deriveStatus("issued", 100, 40)).toBe("partial");
    expect(deriveStatus("issued", 100, 0)).toBe("issued");
    expect(deriveStatus("draft", 100, 100)).toBe("draft");
    expect(deriveStatus("cancelled", 100, 0)).toBe("cancelled");
  });
});

describe("parseInvoiceForm", () => {
  it("accepts Persian digits and computes totals server-side", () => {
    const f = form(
      { number: "1001", type: "invoice", status: "issued", issuedAt: "2026-12-29", discount: "۵۰۰٬۰۰۰", paidAmount: "۴٬۰۰۰٬۰۰۰" },
      oneItem,
    );
    const { data, errors } = parseInvoiceForm(f.get, f.getAll);
    expect(errors).toEqual({});
    expect(data.subtotal).toBe(8500000);
    expect(data.total).toBe(8000000);
    expect(data.status).toBe("partial");
    expect(data.items[0].lineTotal).toBe(8500000);
    expect(data.items[0].templateId).toBe("tpl1");
  });
  it("fully paid invoice becomes paid, proforma draft stays draft", () => {
    const f = form(
      { number: "1002", type: "proforma", status: "draft", issuedAt: "2026-12-29", paidAmount: "8500000" },
      oneItem,
    );
    expect(parseInvoiceForm(f.get, f.getAll).data.status).toBe("draft");
    const g = form(
      { number: "1003", type: "invoice", status: "issued", issuedAt: "2026-12-29", paidAmount: "8500000" },
      oneItem,
    );
    expect(parseInvoiceForm(g.get, g.getAll).data.status).toBe("paid");
  });
  it("rejects empty items, bad quantity/price, discount and overpayment", () => {
    const empty = form({ number: "1", issuedAt: "2026-12-29" }, { itemDescription: [""], itemQuantity: [""], itemUnitPrice: [""], itemTemplateId: [""] });
    expect(parseInvoiceForm(empty.get, empty.getAll).errors.items).toBeTruthy();

    const bad = form(
      { number: "", issuedAt: "2026-12-29", dueAt: "2026-12-01", discount: "99999999", paidAmount: "-5" },
      { itemDescription: ["x", "y"], itemQuantity: ["0", "2.5"], itemUnitPrice: ["-1", "100"], itemTemplateId: ["", ""] },
    );
    const { errors } = parseInvoiceForm(bad.get, bad.getAll);
    expect(errors.number).toBeTruthy();
    expect(errors.dueAt).toBeTruthy();
    expect(errors["item-0"]).toBeTruthy();
    expect(errors["item-1"]).toBeTruthy();
    expect(errors.paidAmount).toBeTruthy();
  });
  it("discount above subtotal and paid above total are errors", () => {
    const f = form(
      { number: "1004", issuedAt: "2026-12-29", discount: "9000000" }, oneItem,
    );
    expect(parseInvoiceForm(f.get, f.getAll).errors.discount).toBeTruthy();
    const g = form(
      { number: "1005", issuedAt: "2026-12-29", paidAmount: "9000000" }, oneItem,
    );
    expect(parseInvoiceForm(g.get, g.getAll).errors.paidAmount).toBeTruthy();
  });
  it("skips fully empty extra rows", () => {
    const f = form(
      { number: "1006", issuedAt: "2026-12-29" },
      { itemDescription: ["جعبه", ""], itemQuantity: ["2", ""], itemUnitPrice: ["1000", ""], itemTemplateId: ["", ""] },
    );
    const { data, errors } = parseInvoiceForm(f.get, f.getAll);
    expect(errors).toEqual({});
    expect(data.items).toHaveLength(1);
  });
});

describe("validatePayment / normalizeMoneyText", () => {
  it("accepts Persian-digit payment within remaining", () => {
    expect(validatePayment("۱٬۵۰۰٬۰۰۰", 2000000)).toEqual({ amount: 1500000, error: null });
  });
  it("rejects zero, negative and over-remaining payments", () => {
    expect(validatePayment("0", 100).error).toBeTruthy();
    expect(validatePayment("-5", 100).error).toBeTruthy();
    expect(validatePayment("200", 100).error).toBeTruthy();
    expect(validatePayment("abc", 100).error).toBeTruthy();
  });
  it("normalizes digits and separators", () => {
    expect(normalizeMoneyText("۸٬۵۰۰٬۰۰۰")).toBe("8500000");
  });
});

describe("buildInvoiceSearchWhere", () => {
  it("filters by status/type and searches number/customer/item", () => {
    const where = buildInvoiceSearchWhere({ q: "شیرینی", status: "partial", type: "invoice" }) as { status: string; type: string; OR: unknown[] };
    expect(where.status).toBe("partial");
    expect(where.type).toBe("invoice");
    expect(where.OR.length).toBeGreaterThanOrEqual(5);
  });
  it("empty filter gives empty where", () => {
    expect(buildInvoiceSearchWhere({})).toEqual({});
  });
});
