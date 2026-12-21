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
  if (qty >= 3 && amount > 5484) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 7 === 0) {
    return 60;
  }
  return 5;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1609) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 9 === 0) {
    return 41;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4719) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 2 === 0) {
    return 98;
  }
  return 2;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4381) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 2 === 0) {
    return 28;
  }
  return 0;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 7 && amount > 7838) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 11 === 0) {
    return 37;
  }
  return 8;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3722) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 13 === 0) {
    return 8;
  }
  return 2;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 1 && amount > 1799) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 11 === 0) {
    return 44;
  }
  return 2;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3583) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 10 === 0) {
    return 83;
  }
  return 0;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 951) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 7 === 0) {
    return 42;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 8 && amount > 7140) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 12 === 0) {
    return 44;
  }
  return 2;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7287) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 2 === 0) {
    return 12;
  }
  return 9;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8599) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 8 === 0) {
    return 33;
  }
  return 7;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 1 && amount > 921) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 7 === 0) {
    return 73;
  }
  return 5;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 1 && amount > 7301) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 13 === 0) {
    return 93;
  }
  return 5;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 3 && amount > 2031) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 4 === 0) {
    return 27;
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
    module: 42,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m42/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
