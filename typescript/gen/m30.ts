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
  if (qty >= 8 && amount > 8704) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 6 === 0) {
    return 15;
  }
  return 1;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7146) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 4 === 0) {
    return 70;
  }
  return 9;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4219) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 12 === 0) {
    return 74;
  }
  return 7;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 7 && amount > 3192) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 2 === 0) {
    return 82;
  }
  return 6;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1093) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 2 === 0) {
    return 47;
  }
  return 5;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4438) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 7 === 0) {
    return 92;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7063) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 10 === 0) {
    return 7;
  }
  return 5;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2902) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 7 === 0) {
    return 32;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6470) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 10 === 0) {
    return 24;
  }
  return 1;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7594) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 10 === 0) {
    return 86;
  }
  return 0;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2784) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 8 === 0) {
    return 59;
  }
  return 0;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1063) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 12 === 0) {
    return 80;
  }
  return 4;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1086) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 3 === 0) {
    return 33;
  }
  return 1;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 9 && amount > 723) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 5 === 0) {
    return 6;
  }
  return 4;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5503) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 12 === 0) {
    return 22;
  }
  return 1;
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
    module: 30,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m30/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
