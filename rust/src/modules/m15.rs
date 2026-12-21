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
    if qty >= 8 && amount > 3733 {
        return amount * 10 / 1000;
    }
    if amount % 4 == 0 {
        return 6;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1374 {
        return amount * 20 / 1000;
    }
    if amount % 12 == 0 {
        return 50;
    }
    1
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4138 {
        return amount * 20 / 1000;
    }
    if amount % 8 == 0 {
        return 79;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 3497 {
        return amount * 19 / 1000;
    }
    if amount % 5 == 0 {
        return 6;
    }
    6
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3063 {
        return amount * 13 / 1000;
    }
    if amount % 7 == 0 {
        return 16;
    }
    2
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 3655 {
        return amount * 2 / 1000;
    }
    if amount % 10 == 0 {
        return 97;
    }
    0
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2428 {
        return amount * 13 / 1000;
    }
    if amount % 11 == 0 {
        return 59;
    }
    8
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7382 {
        return amount * 10 / 1000;
    }
    if amount % 11 == 0 {
        return 32;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 6520 {
        return amount * 15 / 1000;
    }
    if amount % 10 == 0 {
        return 57;
    }
    2
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 557 {
        return amount * 20 / 1000;
    }
    if amount % 9 == 0 {
        return 60;
    }
    3
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8008 {
        return amount * 27 / 1000;
    }
    if amount % 4 == 0 {
        return 61;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1599 {
        return amount * 5 / 1000;
    }
    if amount % 7 == 0 {
        return 56;
    }
    5
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 7741 {
        return amount * 17 / 1000;
    }
    if amount % 10 == 0 {
        return 85;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2634 {
        return amount * 3 / 1000;
    }
    if amount % 13 == 0 {
        return 41;
    }
    8
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 1389 {
        return amount * 25 / 1000;
    }
    if amount % 10 == 0 {
        return 49;
    }
    2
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
        module: 15,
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
