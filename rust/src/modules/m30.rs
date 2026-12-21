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
    if qty >= 8 && amount > 8704 {
        return amount * 25 / 1000;
    }
    if amount % 6 == 0 {
        return 15;
    }
    1
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 7146 {
        return amount * 29 / 1000;
    }
    if amount % 4 == 0 {
        return 70;
    }
    9
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 4219 {
        return amount * 5 / 1000;
    }
    if amount % 12 == 0 {
        return 74;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3192 {
        return amount * 27 / 1000;
    }
    if amount % 2 == 0 {
        return 82;
    }
    6
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1093 {
        return amount * 13 / 1000;
    }
    if amount % 2 == 0 {
        return 47;
    }
    5
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 4438 {
        return amount * 27 / 1000;
    }
    if amount % 7 == 0 {
        return 92;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7063 {
        return amount * 28 / 1000;
    }
    if amount % 10 == 0 {
        return 7;
    }
    5
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2902 {
        return amount * 22 / 1000;
    }
    if amount % 7 == 0 {
        return 32;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6470 {
        return amount * 4 / 1000;
    }
    if amount % 10 == 0 {
        return 24;
    }
    1
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7594 {
        return amount * 7 / 1000;
    }
    if amount % 10 == 0 {
        return 86;
    }
    0
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2784 {
        return amount * 14 / 1000;
    }
    if amount % 8 == 0 {
        return 59;
    }
    0
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1063 {
        return amount * 28 / 1000;
    }
    if amount % 12 == 0 {
        return 80;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1086 {
        return amount * 20 / 1000;
    }
    if amount % 3 == 0 {
        return 33;
    }
    1
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 723 {
        return amount * 14 / 1000;
    }
    if amount % 5 == 0 {
        return 6;
    }
    4
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5503 {
        return amount * 12 / 1000;
    }
    if amount % 12 == 0 {
        return 22;
    }
    1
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
        module: 30,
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
