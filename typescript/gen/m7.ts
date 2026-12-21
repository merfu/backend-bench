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
  if (qty >= 4 && amount > 4261) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 5 === 0) {
    return 91;
  }
  return 2;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6194) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 4 === 0) {
    return 2;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7557) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 2 === 0) {
    return 11;
  }
  return 6;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5119) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 5 === 0) {
    return 89;
  }
  return 4;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 1 && amount > 8027) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 4 === 0) {
    return 35;
  }
  return 7;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4812) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 7 === 0) {
    return 71;
  }
  return 5;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1064) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 6 === 0) {
    return 28;
  }
  return 5;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 3 && amount > 517) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 8 === 0) {
    return 11;
  }
  return 7;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8737) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 5 === 0) {
    return 32;
  }
  return 8;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1988) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 3 === 0) {
    return 19;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6954) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 6 === 0) {
    return 39;
  }
  return 3;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3043) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 13 === 0) {
    return 77;
  }
  return 6;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8596) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 6 === 0) {
    return 93;
  }
  return 9;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 3 && amount > 1217) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 13 === 0) {
    return 66;
  }
  return 6;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2782) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 10 === 0) {
    return 97;
  }
  return 8;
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
    module: 7,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m7/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
