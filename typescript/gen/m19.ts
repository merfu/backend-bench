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
  if (qty >= 4 && amount > 3870) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 3 === 0) {
    return 5;
  }
  return 0;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 2 && amount > 5208) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 3 === 0) {
    return 17;
  }
  return 1;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 5324) {
    return Math.trunc((amount * 11) / 1000);
  }
  if (amount % 7 === 0) {
    return 55;
  }
  return 4;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6249) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 6 === 0) {
    return 7;
  }
  return 5;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8753) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 6 === 0) {
    return 80;
  }
  return 0;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 7 && amount > 1011) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 10 === 0) {
    return 99;
  }
  return 1;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8183) {
    return Math.trunc((amount * 23) / 1000);
  }
  if (amount % 2 === 0) {
    return 69;
  }
  return 9;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1989) {
    return Math.trunc((amount * 19) / 1000);
  }
  if (amount % 6 === 0) {
    return 22;
  }
  return 6;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 3810) {
    return Math.trunc((amount * 10) / 1000);
  }
  if (amount % 2 === 0) {
    return 1;
  }
  return 5;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2067) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 13 === 0) {
    return 24;
  }
  return 7;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 6 && amount > 8940) {
    return Math.trunc((amount * 9) / 1000);
  }
  if (amount % 11 === 0) {
    return 21;
  }
  return 4;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 4 && amount > 4293) {
    return Math.trunc((amount * 16) / 1000);
  }
  if (amount % 4 === 0) {
    return 15;
  }
  return 1;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 8 && amount > 2213) {
    return Math.trunc((amount * 21) / 1000);
  }
  if (amount % 7 === 0) {
    return 46;
  }
  return 1;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 7 && amount > 6965) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 13 === 0) {
    return 12;
  }
  return 6;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6594) {
    return Math.trunc((amount * 7) / 1000);
  }
  if (amount % 6 === 0) {
    return 34;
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
    module: 19,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m19/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
