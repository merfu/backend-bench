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
    if qty >= 7 && amount > 1834 {
        return amount * 26 / 1000;
    }
    if amount % 2 == 0 {
        return 93;
    }
    5
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7399 {
        return amount * 12 / 1000;
    }
    if amount % 9 == 0 {
        return 85;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6126 {
        return amount * 17 / 1000;
    }
    if amount % 12 == 0 {
        return 4;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7829 {
        return amount * 23 / 1000;
    }
    if amount % 3 == 0 {
        return 19;
    }
    9
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7321 {
        return amount * 12 / 1000;
    }
    if amount % 10 == 0 {
        return 31;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6993 {
        return amount * 9 / 1000;
    }
    if amount % 3 == 0 {
        return 30;
    }
    2
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 2339 {
        return amount * 8 / 1000;
    }
    if amount % 6 == 0 {
        return 84;
    }
    1
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 4621 {
        return amount * 23 / 1000;
    }
    if amount % 9 == 0 {
        return 30;
    }
    8
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4211 {
        return amount * 18 / 1000;
    }
    if amount % 11 == 0 {
        return 90;
    }
    1
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1814 {
        return amount * 28 / 1000;
    }
    if amount % 8 == 0 {
        return 87;
    }
    1
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2700 {
        return amount * 28 / 1000;
    }
    if amount % 10 == 0 {
        return 71;
    }
    8
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8940 {
        return amount * 4 / 1000;
    }
    if amount % 9 == 0 {
        return 88;
    }
    6
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3305 {
        return amount * 7 / 1000;
    }
    if amount % 11 == 0 {
        return 61;
    }
    1
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 6617 {
        return amount * 25 / 1000;
    }
    if amount % 11 == 0 {
        return 8;
    }
    6
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 1273 {
        return amount * 12 / 1000;
    }
    if amount % 2 == 0 {
        return 2;
    }
    9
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
        module: 39,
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
