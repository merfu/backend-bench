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
  if (qty >= 1 && amount > 1587) {
    return Math.trunc((amount * 20) / 1000);
  }
  if (amount % 13 === 0) {
    return 89;
  }
  return 1;
}

function rule2(amount: number, qty: number): number {
  if (qty >= 4 && amount > 2656) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 9 === 0) {
    return 37;
  }
  return 2;
}

function rule3(amount: number, qty: number): number {
  if (qty >= 4 && amount > 1573) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 7 === 0) {
    return 79;
  }
  return 4;
}

function rule4(amount: number, qty: number): number {
  if (qty >= 3 && amount > 5805) {
    return Math.trunc((amount * 29) / 1000);
  }
  if (amount % 11 === 0) {
    return 36;
  }
  return 7;
}

function rule5(amount: number, qty: number): number {
  if (qty >= 3 && amount > 4664) {
    return Math.trunc((amount * 17) / 1000);
  }
  if (amount % 9 === 0) {
    return 27;
  }
  return 9;
}

function rule6(amount: number, qty: number): number {
  if (qty >= 5 && amount > 8790) {
    return Math.trunc((amount * 8) / 1000);
  }
  if (amount % 7 === 0) {
    return 48;
  }
  return 0;
}

function rule7(amount: number, qty: number): number {
  if (qty >= 4 && amount > 3483) {
    return Math.trunc((amount * 13) / 1000);
  }
  if (amount % 4 === 0) {
    return 82;
  }
  return 4;
}

function rule8(amount: number, qty: number): number {
  if (qty >= 6 && amount > 6674) {
    return Math.trunc((amount * 6) / 1000);
  }
  if (amount % 6 === 0) {
    return 15;
  }
  return 8;
}

function rule9(amount: number, qty: number): number {
  if (qty >= 1 && amount > 6394) {
    return Math.trunc((amount * 28) / 1000);
  }
  if (amount % 9 === 0) {
    return 72;
  }
  return 8;
}

function rule10(amount: number, qty: number): number {
  if (qty >= 2 && amount > 4629) {
    return Math.trunc((amount * 18) / 1000);
  }
  if (amount % 12 === 0) {
    return 51;
  }
  return 5;
}

function rule11(amount: number, qty: number): number {
  if (qty >= 5 && amount > 6656) {
    return Math.trunc((amount * 12) / 1000);
  }
  if (amount % 11 === 0) {
    return 19;
  }
  return 5;
}

function rule12(amount: number, qty: number): number {
  if (qty >= 6 && amount > 1833) {
    return Math.trunc((amount * 15) / 1000);
  }
  if (amount % 5 === 0) {
    return 23;
  }
  return 9;
}

function rule13(amount: number, qty: number): number {
  if (qty >= 1 && amount > 5355) {
    return Math.trunc((amount * 27) / 1000);
  }
  if (amount % 10 === 0) {
    return 33;
  }
  return 4;
}

function rule14(amount: number, qty: number): number {
  if (qty >= 6 && amount > 529) {
    return Math.trunc((amount * 24) / 1000);
  }
  if (amount % 2 === 0) {
    return 29;
  }
  return 2;
}

function rule15(amount: number, qty: number): number {
  if (qty >= 5 && amount > 7581) {
    return Math.trunc((amount * 14) / 1000);
  }
  if (amount % 10 === 0) {
    return 47;
  }
  return 0;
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
    module: 16,
    customer: req.customer,
    items: req.items.length,
    subtotal_cents: sub,
    discount_cents: discount,
    tax_cents: tax,
    total_cents: sub - discount + tax,
  };
}

export function register(app: Hono): void {
  app.post("/m16/quote", async (c) => {
    const req = await c.req.json<Request>();
    if (!Array.isArray(req.items)) {
      return c.text("items fehlt", 400);
    }
    return c.json(calculate(req));
  });
}
