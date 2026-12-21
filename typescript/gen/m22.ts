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
  if (qty >= 9 && amount > 4086) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 8 === 0) {
    return 60;
  }
  return 3;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 3 && amount > 2618) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 3 === 0) {
    return 82;
  }
  return 3;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 8 && amount > 4202) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 4 === 0) {
    return 46;
  }
  return 6;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5322) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 10 === 0) {
    return 84;
  }
  return 2;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6312) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 5 === 0) {
    return 35;
  }
  return 6;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7481) {
    return Math.trunc((amount * 22) / 1000);
  }
  if (amount % 4 === 0) {
    return 62;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6365) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 12 === 0) {
    return 39;
  }
  return 5;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8444) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 11 === 0) {
    return 82;
  }
  return 1;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 6 && amount > 3002) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 6 === 0) {
    return 50;
  }
  return 0;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5819) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 4 === 0) {
    return 68;
  }
  return 5;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 1 && amount > 688) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 3 === 0) {
    return 84;
  }
  return 4;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2163) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 4 === 0) {
    return 30;
  }
  return 2;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 8 && amount > 6176) {
    return Math.trunc((amount * 26) / 1000);
  }
  if (amount % 4 === 0) {
    return 27;
  }
  return 6;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3251) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 13 === 0) {
    return 78;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 9 && amount > 5366) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 9 === 0) {
    return 89;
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
    module: 22,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m22/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
