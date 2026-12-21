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
  if (qty >= 8 && amount > 3733) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 4 === 0) {
    return 6;
  }
  return 7;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 6 && amount > 1374) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 12 === 0) {
    return 50;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 3 && amount > 4138) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 8 === 0) {
    return 79;
  }
  return 3;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 8 && amount > 3497) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 5 === 0) {
    return 6;
  }
  return 6;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3063) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 7 === 0) {
    return 16;
  }
  return 2;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3655) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 10 === 0) {
    return 97;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 6 && amount > 2428) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 11 === 0) {
    return 59;
  }
  return 8;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7382) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 11 === 0) {
    return 32;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6520) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 10 === 0) {
    return 57;
  }
  return 2;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 1 && amount > 557) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 9 === 0) {
    return 60;
  }
  return 3;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 8 && amount > 8008) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 4 === 0) {
    return 61;
  }
  return 6;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1599) {
    return Math.trunc((amount * 5) / 1000);
  }
  if (amount % 7 === 0) {
    return 56;
  }
  return 5;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7741) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 10 === 0) {
    return 85;
  }
  return 0;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 1 && amount > 2634) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 13 === 0) {
    return 41;
  }
  return 8;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 2 && amount > 1389) {
    return Math.trunc((amount * 25) / 1000);
  }
  if (amount % 10 === 0) {
    return 49;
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
    module: 15,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m15/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
