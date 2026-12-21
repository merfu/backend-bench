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
    if qty >= 9 && amount > 1788 {
        return amount * 24 / 1000;
    }
    if amount % 9 == 0 {
        return 86;
    }
    1
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2440 {
        return amount * 9 / 1000;
    }
    if amount % 8 == 0 {
        return 30;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8578 {
        return amount * 18 / 1000;
    }
    if amount % 2 == 0 {
        return 62;
    }
    7
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8550 {
        return amount * 8 / 1000;
    }
    if amount % 9 == 0 {
        return 22;
    }
    8
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3127 {
        return amount * 27 / 1000;
    }
    if amount % 7 == 0 {
        return 60;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5363 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 48;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1735 {
        return amount * 6 / 1000;
    }
    if amount % 12 == 0 {
        return 47;
    }
    0
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 1251 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 43;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 8432 {
        return amount * 16 / 1000;
    }
    if amount % 4 == 0 {
        return 5;
    }
    3
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 2579 {
        return amount * 11 / 1000;
    }
    if amount % 3 == 0 {
        return 85;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8274 {
        return amount * 25 / 1000;
    }
    if amount % 10 == 0 {
        return 71;
    }
    3
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7630 {
        return amount * 11 / 1000;
    }
    if amount % 8 == 0 {
        return 33;
    }
    8
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5237 {
        return amount * 10 / 1000;
    }
    if amount % 7 == 0 {
        return 64;
    }
    6
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8753 {
        return amount * 9 / 1000;
    }
    if amount % 10 == 0 {
        return 45;
    }
    3
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2432 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 41;
    }
    4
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
        module: 23,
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
