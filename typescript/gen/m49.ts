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
  if (qty >= 1 && amount > 2744) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 3 === 0) {
    return 77;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 3 && amount > 732) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 13 === 0) {
    return 72;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 8 && amount > 4117) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 13 === 0) {
    return 87;
  }
  return 4;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3104) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 13 === 0) {
    return 27;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 8129) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 5 === 0) {
    return 12;
  }
  return 0;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4166) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 6 === 0) {
    return 91;
  }
  return 7;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 3036) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 2 === 0) {
    return 90;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3123) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 38;
  }
  return 3;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3022) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 6 === 0) {
    return 42;
  }
  return 8;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2988) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 12 === 0) {
    return 30;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5867) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 4 === 0) {
    return 83;
  }
  return 4;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2033) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 9 === 0) {
    return 20;
  }
  return 2;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 7 && amount > 5958) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 8 === 0) {
    return 15;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2500) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 5 === 0) {
    return 84;
  }
  return 8;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 1694) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 9 === 0) {
    return 45;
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
    module: 49,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m49/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
