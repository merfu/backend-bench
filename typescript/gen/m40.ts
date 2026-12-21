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
  if (qty >= 4 && amount > 8031) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 3 === 0) {
    return 91;
  }
  return 2;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1936) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 5 === 0) {
    return 73;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3252) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 13 === 0) {
    return 44;
  }
  return 0;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2510) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 7 === 0) {
    return 66;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8511) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 11 === 0) {
    return 46;
  }
  return 1;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 6 && amount > 5863) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 11 === 0) {
    return 15;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4671) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 5 === 0) {
    return 89;
  }
  return 7;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7706) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 2 === 0) {
    return 63;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4733) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 4 === 0) {
    return 71;
  }
  return 4;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 7 && amount > 2863) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 6 === 0) {
    return 69;
  }
  return 4;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 726) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 7 === 0) {
    return 20;
  }
  return 7;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8429) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 2 === 0) {
    return 5;
  }
  return 1;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 3 && amount > 6931) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 21;
  }
  return 7;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4255) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 11 === 0) {
    return 67;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 6 && amount > 5894) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 5 === 0) {
    return 40;
  }
  return 2;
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
    module: 40,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m40/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
