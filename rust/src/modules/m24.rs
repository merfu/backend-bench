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
    if qty >= 3 && amount > 1934 {
        return amount * 26 / 1000;
    }
    if amount % 2 == 0 {
        return 52;
    }
    8
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1314 {
        return amount * 13 / 1000;
    }
    if amount % 6 == 0 {
        return 14;
    }
    0
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3611 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 78;
    }
    0
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 6661 {
        return amount * 20 / 1000;
    }
    if amount % 4 == 0 {
        return 81;
    }
    9
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3981 {
        return amount * 2 / 1000;
    }
    if amount % 12 == 0 {
        return 82;
    }
    7
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2160 {
        return amount * 22 / 1000;
    }
    if amount % 4 == 0 {
        return 5;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 719 {
        return amount * 12 / 1000;
    }
    if amount % 4 == 0 {
        return 40;
    }
    8
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5448 {
        return amount * 6 / 1000;
    }
    if amount % 8 == 0 {
        return 5;
    }
    5
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7556 {
        return amount * 19 / 1000;
    }
    if amount % 12 == 0 {
        return 75;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1145 {
        return amount * 27 / 1000;
    }
    if amount % 3 == 0 {
        return 54;
    }
    9
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 7814 {
        return amount * 3 / 1000;
    }
    if amount % 2 == 0 {
        return 88;
    }
    6
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8289 {
        return amount * 25 / 1000;
    }
    if amount % 8 == 0 {
        return 71;
    }
    1
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8236 {
        return amount * 7 / 1000;
    }
    if amount % 4 == 0 {
        return 81;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 578 {
        return amount * 1 / 1000;
    }
    if amount % 12 == 0 {
        return 86;
    }
    1
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 4075 {
        return amount * 28 / 1000;
    }
    if amount % 3 == 0 {
        return 17;
    }
    7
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
        module: 24,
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
