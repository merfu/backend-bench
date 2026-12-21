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
  if (qty >= 5 && amount > 2804) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 11 === 0) {
    return 19;
  }
  return 4;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8691) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 10 === 0) {
    return 11;
  }
  return 8;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8442) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 8 === 0) {
    return 26;
  }
  return 3;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1443) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 8 === 0) {
    return 60;
  }
  return 3;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 5 && amount > 653) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 8 === 0) {
    return 59;
  }
  return 8;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6318) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 3 === 0) {
    return 30;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 9 && amount > 4752) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 10 === 0) {
    return 42;
  }
  return 7;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3807) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 5 === 0) {
    return 25;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 3 && amount > 5248) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 11 === 0) {
    return 73;
  }
  return 5;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 7 && amount > 8974) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 4 === 0) {
    return 32;
  }
  return 0;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6628) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 3 === 0) {
    return 48;
  }
  return 7;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3058) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 11 === 0) {
    return 4;
  }
  return 5;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 5 && amount > 837) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 2 === 0) {
    return 27;
  }
  return 9;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 8 && amount > 3999) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 6 === 0) {
    return 55;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2644) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 2 === 0) {
    return 44;
  }
  return 3;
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
    module: 26,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m26/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
