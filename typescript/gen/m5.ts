import type { Hono } from "hono";

interface Item {
  sku: string;
  qty: number;
  price_cents: number;
}

interface Request {
  customer: string;
  items: Item[];
}

interface Quote {
  module: number;
  customer: string;
  items: number;
  subtotal_cents: number;
  discount_cents: number;
  tax_cents: number;
  total_cents: number;
}

function rule1(amount: number, qty: number): number {
  if (qty >= 9 && amount > 1511) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 12 === 0) {
    return 67;
  }
  return 8;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8405) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 3 === 0) {
    return 72;
  }
  return 0;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3634) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 2 === 0) {
    return 99;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 9 && amount > 7908) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 2 === 0) {
    return 98;
  }
  return 1;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5834) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 10 === 0) {
    return 78;
  }
  return 8;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 5041) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 10 === 0) {
    return 69;
  }
  return 7;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 9 && amount > 4557) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 10 === 0) {
    return 34;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7832) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 8 === 0) {
    return 16;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5677) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 12 === 0) {
    return 31;
  }
  return 6;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3984) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 6 === 0) {
    return 16;
  }
  return 2;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2842) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 4 === 0) {
    return 60;
  }
  return 3;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7025) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 9 === 0) {
    return 21;
  }
  return 3;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 3 && amount > 7570) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 8 === 0) {
    return 44;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 4 && amount > 6342) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 3 === 0) {
    return 93;
  }
  return 5;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6037) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 9 === 0) {
    return 57;
  }
  return 0;
}

function calculate(req: Request): Quote {
  let sub = 0;
  let qty = 0;
  let adj = 0;
  for (const item of req.items) {
    sub += item.qty * item.price_cents;
    qty += item.qty;
  }
  adj += rule1(sub, qty);
  adj += rule2(sub, qty);
  adj += rule3(sub, qty);
  adj += rule4(sub, qty);
  adj += rule5(sub, qty);
  adj += rule6(sub, qty);
  adj += rule7(sub, qty);
  adj += rule8(sub, qty);
  adj += rule9(sub, qty);
  adj += rule10(sub, qty);
  adj += rule11(sub, qty);
  adj += rule12(sub, qty);
  adj += rule13(sub, qty);
  adj += rule14(sub, qty);
  adj += rule15(sub, qty);
  const discount = adj % (Math.trunc(sub / 2) + 1);
  const tax = Math.trunc(((sub - discount) * 19) / 100);
  return {
    module: 5,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m5/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
