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
  if (qty >= 7 && amount > 7711) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 11 === 0) {
    return 76;
  }
  return 5;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2011) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 7 === 0) {
    return 41;
  }
  return 5;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5589) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 4 === 0) {
    return 15;
  }
  return 4;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8837) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 8 === 0) {
    return 81;
  }
  return 2;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5250) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 10 === 0) {
    return 27;
  }
  return 8;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 7254) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 2 === 0) {
    return 81;
  }
  return 9;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6286) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 12 === 0) {
    return 82;
  }
  return 0;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 7 && amount > 675) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 2 === 0) {
    return 40;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5488) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 3 === 0) {
    return 76;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3721) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 9 === 0) {
    return 99;
  }
  return 8;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8926) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 11 === 0) {
    return 26;
  }
  return 6;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 2881) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 10 === 0) {
    return 98;
  }
  return 8;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 2 && amount > 975) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 3 === 0) {
    return 22;
  }
  return 8;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8159) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 8 === 0) {
    return 8;
  }
  return 0;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2858) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 5 === 0) {
    return 46;
  }
  return 4;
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
    module: 33,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m33/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
