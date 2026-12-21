use axum::Json;
use serde::{Deserialize, Serialize};

#[derive(Deserialize)]
pub struct Item {
    #[allow(dead_code)]
    sku: String,
    qty: i64,
    price_cents: i64,
}

#[derive(Deserialize)]
pub struct Request {
    customer: String,
    items: Vec<Item>,
}

#[derive(Serialize)]
pub struct Quote {
    module: u32,
    customer: String,
    items: usize,
    subtotal_cents: i64,
    discount_cents: i64,
    tax_cents: i64,
    total_cents: i64,
}

fn rule1(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 603 {
        return amount * 4 / 1000;
    }
    if amount % 12 == 0 {
        return 77;
    }
    9
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4065 {
        return amount * 2 / 1000;
    }
    if amount % 7 == 0 {
        return 44;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3841 {
        return amount * 9 / 1000;
    }
    if amount % 2 == 0 {
        return 77;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5861 {
        return amount * 14 / 1000;
    }
    if amount % 12 == 0 {
        return 48;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1776 {
        return amount * 7 / 1000;
    }
    if amount % 2 == 0 {
        return 64;
    }
    8
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1536 {
        return amount * 14 / 1000;
    }
    if amount % 3 == 0 {
        return 51;
    }
    8
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 1993 {
        return amount * 21 / 1000;
    }
    if amount % 4 == 0 {
        return 51;
    }
    4
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 5141 {
        return amount * 22 / 1000;
    }
    if amount % 6 == 0 {
        return 54;
    }
    0
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6352 {
        return amount * 14 / 1000;
    }
    if amount % 8 == 0 {
        return 3;
    }
    5
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6901 {
        return amount * 24 / 1000;
    }
    if amount % 8 == 0 {
        return 27;
    }
    0
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3065 {
        return amount * 14 / 1000;
    }
    if amount % 3 == 0 {
        return 12;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8051 {
        return amount * 25 / 1000;
    }
    if amount % 4 == 0 {
        return 17;
    }
    0
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2834 {
        return amount * 21 / 1000;
    }
    if amount % 8 == 0 {
        return 12;
    }
    9
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8765 {
        return amount * 6 / 1000;
    }
    if amount % 4 == 0 {
        return 45;
    }
    4
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 3314 {
        return amount * 30 / 1000;
    }
    if amount % 3 == 0 {
        return 14;
    }
    6
}

fn calculate(req: Request) -> Quote {
    let sub: i64 = req.items.iter().map(|i| i.qty * i.price_cents).sum();
    let qty: i64 = req.items.iter().map(|i| i.qty).sum();
    let mut adj = 0;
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
    let discount = adj % (sub / 2 + 1);
    let tax = (sub - discount) * 19 / 100;
    Quote {
        module: 14,
        items: req.items.len(),
        customer: req.customer,
        subtotal_cents: sub,
        discount_cents: discount,
        tax_cents: tax,
        total_cents: sub - discount + tax,
    }
}

pub async fn quote(Json(req): Json<Request>) -> Json<Quote> {
    Json(calculate(req))
}
