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
    if qty >= 4 && amount > 7062 {
        return amount * 12 / 1000;
    }
    if amount % 12 == 0 {
        return 13;
    }
    2
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2387 {
        return amount * 9 / 1000;
    }
    if amount % 11 == 0 {
        return 94;
    }
    3
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7129 {
        return amount * 2 / 1000;
    }
    if amount % 11 == 0 {
        return 21;
    }
    6
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 5465 {
        return amount * 5 / 1000;
    }
    if amount % 8 == 0 {
        return 95;
    }
    0
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5594 {
        return amount * 21 / 1000;
    }
    if amount % 12 == 0 {
        return 23;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8657 {
        return amount * 23 / 1000;
    }
    if amount % 10 == 0 {
        return 33;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 515 {
        return amount * 4 / 1000;
    }
    if amount % 12 == 0 {
        return 37;
    }
    0
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4505 {
        return amount * 22 / 1000;
    }
    if amount % 3 == 0 {
        return 5;
    }
    5
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6163 {
        return amount * 24 / 1000;
    }
    if amount % 3 == 0 {
        return 54;
    }
    6
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 5106 {
        return amount * 17 / 1000;
    }
    if amount % 3 == 0 {
        return 45;
    }
    6
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6075 {
        return amount * 23 / 1000;
    }
    if amount % 10 == 0 {
        return 95;
    }
    7
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 1389 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 27;
    }
    6
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2591 {
        return amount * 16 / 1000;
    }
    if amount % 5 == 0 {
        return 6;
    }
    8
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3359 {
        return amount * 18 / 1000;
    }
    if amount % 4 == 0 {
        return 82;
    }
    3
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 4764 {
        return amount * 8 / 1000;
    }
    if amount % 2 == 0 {
        return 22;
    }
    5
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
        module: 36,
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
