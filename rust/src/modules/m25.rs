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
    if qty >= 1 && amount > 5012 {
        return amount * 24 / 1000;
    }
    if amount % 11 == 0 {
        return 32;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 1321 {
        return amount * 12 / 1000;
    }
    if amount % 13 == 0 {
        return 92;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5302 {
        return amount * 21 / 1000;
    }
    if amount % 10 == 0 {
        return 91;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4662 {
        return amount * 30 / 1000;
    }
    if amount % 2 == 0 {
        return 92;
    }
    0
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1492 {
        return amount * 1 / 1000;
    }
    if amount % 12 == 0 {
        return 88;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6872 {
        return amount * 10 / 1000;
    }
    if amount % 6 == 0 {
        return 94;
    }
    9
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8468 {
        return amount * 20 / 1000;
    }
    if amount % 2 == 0 {
        return 41;
    }
    5
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8197 {
        return amount * 22 / 1000;
    }
    if amount % 4 == 0 {
        return 19;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3187 {
        return amount * 21 / 1000;
    }
    if amount % 8 == 0 {
        return 62;
    }
    6
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4956 {
        return amount * 26 / 1000;
    }
    if amount % 11 == 0 {
        return 43;
    }
    4
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1493 {
        return amount * 20 / 1000;
    }
    if amount % 12 == 0 {
        return 91;
    }
    9
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 753 {
        return amount * 27 / 1000;
    }
    if amount % 4 == 0 {
        return 77;
    }
    4
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 4532 {
        return amount * 13 / 1000;
    }
    if amount % 8 == 0 {
        return 88;
    }
    6
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7893 {
        return amount * 10 / 1000;
    }
    if amount % 13 == 0 {
        return 1;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4891 {
        return amount * 14 / 1000;
    }
    if amount % 4 == 0 {
        return 76;
    }
    0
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
        module: 25,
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
