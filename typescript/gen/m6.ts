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
  if (qty >= 7 && amount > 5931) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 11 === 0) {
    return 38;
  }
  return 8;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 2348) {
    return Math.trunc((amount * 30) / 1000);
  }
  if (amount % 5 === 0) {
    return 14;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 5 && amount > 4955) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 4 === 0) {
    return 35;
  }
  return 2;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 7 && amount > 4737) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 4 === 0) {
    return 69;
  }
  return 8;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 8 && amount > 5858) {
    return Math.trunc((amount * 3) / 1000);
  }
  if (amount % 6 === 0) {
    return 8;
  }
  return 2;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1686) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 2 === 0) {
    return 82;
  }
  return 1;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 5 && amount > 1872) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 5 === 0) {
    return 9;
  }
  return 4;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 2 && amount > 7934) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 7 === 0) {
    return 71;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 5 && amount > 2617) {
    return Math.trunc((amount * 2) / 1000);
  }
  if (amount % 10 === 0) {
    return 91;
  }
  return 3;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 3145) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 2 === 0) {
    return 24;
  }
  return 3;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 5 && amount > 5497) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 5 === 0) {
    return 38;
  }
  return 7;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 9 && amount > 3414) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 7 === 0) {
    return 3;
  }
  return 4;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 1 && amount > 751) {
    return Math.trunc((amount * 1) / 1000);
  }
  if (amount % 13 === 0) {
    return 65;
  }
  return 8;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 4 && amount > 8925) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 5 === 0) {
    return 58;
  }
  return 1;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 7 && amount > 8610) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 8 === 0) {
    return 65;
  }
  return 4;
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
    module: 6,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m6/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
