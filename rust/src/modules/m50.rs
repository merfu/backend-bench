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
    if qty >= 8 && amount > 2023 {
        return amount * 7 / 1000;
    }
    if amount % 9 == 0 {
        return 36;
    }
    4
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1948 {
        return amount * 7 / 1000;
    }
    if amount % 4 == 0 {
        return 61;
    }
    4
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 5412 {
        return amount * 2 / 1000;
    }
    if amount % 11 == 0 {
        return 77;
    }
    1
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6140 {
        return amount * 7 / 1000;
    }
    if amount % 4 == 0 {
        return 85;
    }
    4
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3317 {
        return amount * 11 / 1000;
    }
    if amount % 7 == 0 {
        return 58;
    }
    7
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 5899 {
        return amount * 24 / 1000;
    }
    if amount % 7 == 0 {
        return 23;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1637 {
        return amount * 24 / 1000;
    }
    if amount % 10 == 0 {
        return 59;
    }
    1
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2350 {
        return amount * 26 / 1000;
    }
    if amount % 4 == 0 {
        return 77;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1088 {
        return amount * 2 / 1000;
    }
    if amount % 2 == 0 {
        return 66;
    }
    9
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 7266 {
        return amount * 21 / 1000;
    }
    if amount % 13 == 0 {
        return 17;
    }
    6
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1749 {
        return amount * 12 / 1000;
    }
    if amount % 13 == 0 {
        return 85;
    }
    2
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3280 {
        return amount * 22 / 1000;
    }
    if amount % 3 == 0 {
        return 43;
    }
    0
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5470 {
        return amount * 5 / 1000;
    }
    if amount % 6 == 0 {
        return 13;
    }
    1
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2418 {
        return amount * 5 / 1000;
    }
    if amount % 9 == 0 {
        return 35;
    }
    8
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2426 {
        return amount * 11 / 1000;
    }
    if amount % 9 == 0 {
        return 32;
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
        module: 50,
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
