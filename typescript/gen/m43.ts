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
  if (qty >= 9 && amount > 1972) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 7 === 0) {
    return 55;
  }
  return 5;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3013) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 11 === 0) {
    return 74;
  }
  return 5;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4724) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 13 === 0) {
    return 62;
  }
  return 0;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7924) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 6 === 0) {
    return 47;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 9 && amount > 4988) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 6 === 0) {
    return 2;
  }
  return 8;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2134) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 7 === 0) {
    return 20;
  }
  return 3;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1973) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 2 === 0) {
    return 80;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1485) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 10 === 0) {
    return 27;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 3 && amount > 4745) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 7 === 0) {
    return 95;
  }
  return 2;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 3 && amount > 3155) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 2 === 0) {
    return 45;
  }
  return 3;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8674) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 12 === 0) {
    return 45;
  }
  return 6;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 8 && amount > 3974) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 2 === 0) {
    return 14;
  }
  return 0;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7083) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 7 === 0) {
    return 8;
  }
  return 3;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 7 && amount > 7216) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 8 === 0) {
    return 85;
  }
  return 3;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 1 && amount > 4627) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 6 === 0) {
    return 91;
  }
  return 6;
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
    module: 43,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m43/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
