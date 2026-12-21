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
  if (qty >= 3 && amount > 8703) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 10 === 0) {
    return 46;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6225) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 5 === 0) {
    return 94;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 3403) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 6 === 0) {
    return 35;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3718) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 2 === 0) {
    return 53;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 6 && amount > 4877) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 7 === 0) {
    return 89;
  }
  return 0;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5122) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 7 === 0) {
    return 89;
  }
  return 6;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7041) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 7 === 0) {
    return 70;
  }
  return 6;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 7 && amount > 2977) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 8 === 0) {
    return 53;
  }
  return 2;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4417) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 10 === 0) {
    return 33;
  }
  return 9;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4444) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 5 === 0) {
    return 85;
  }
  return 1;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1051) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 13 === 0) {
    return 7;
  }
  return 6;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5814) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 12 === 0) {
    return 57;
  }
  return 8;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 6 && amount > 7962) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 2 === 0) {
    return 61;
  }
  return 7;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 9 && amount > 6109) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 10 === 0) {
    return 49;
  }
  return 3;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6319) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 3 === 0) {
    return 51;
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
    module: 45,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m45/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
