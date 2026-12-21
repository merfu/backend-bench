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
  if (qty >= 7 && amount > 4410) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 9 === 0) {
    return 72;
  }
  return 6;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3241) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 4 === 0) {
    return 10;
  }
  return 3;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 9 && amount > 8644) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 5 === 0) {
    return 58;
  }
  return 5;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7502) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 10 === 0) {
    return 25;
  }
  return 3;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3362) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 10 === 0) {
    return 12;
  }
  return 5;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 6534) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 11 === 0) {
    return 26;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6772) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 13 === 0) {
    return 68;
  }
  return 3;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4927) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 2 === 0) {
    return 64;
  }
  return 4;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2562) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 10 === 0) {
    return 68;
  }
  return 3;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4940) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 5 === 0) {
    return 50;
  }
  return 6;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7575) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 2 === 0) {
    return 17;
  }
  return 0;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 7 && amount > 8254) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 9 === 0) {
    return 1;
  }
  return 1;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 7 && amount > 8170) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 5 === 0) {
    return 14;
  }
  return 3;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 3 && amount > 2991) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 12 === 0) {
    return 14;
  }
  return 7;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1147) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 4 === 0) {
    return 30;
  }
  return 9;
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
    module: 10,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m10/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
