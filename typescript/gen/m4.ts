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
  if (qty >= 2 && amount > 4112) {
    return Math.trunc((amount * 4) / 1000);
  }
  if (amount % 5 === 0) {
    return 61;
  }
  return 3;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3848) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 11 === 0) {
    return 79;
  }
  return 0;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6136) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 12 === 0) {
    return 11;
  }
  return 1;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 7 && amount > 3765) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 4 === 0) {
    return 56;
  }
  return 5;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 2 && amount > 6985) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 8 === 0) {
    return 96;
  }
  return 1;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 3 && amount > 3285) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 2 === 0) {
    return 20;
  }
  return 9;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2894) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 11 === 0) {
    return 61;
  }
  return 5;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 3 && amount > 2646) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 2 === 0) {
    return 93;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2781) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 5 === 0) {
    return 28;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 5 && amount > 3986) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 10 === 0) {
    return 31;
  }
  return 9;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 4749) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 8 === 0) {
    return 17;
  }
  return 0;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8006) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 11 === 0) {
    return 67;
  }
  return 6;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 9 && amount > 2642) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 4 === 0) {
    return 68;
  }
  return 8;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7711) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 4 === 0) {
    return 78;
  }
  return 0;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 3 && amount > 3323) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 9 === 0) {
    return 80;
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
    module: 4,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m4/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
