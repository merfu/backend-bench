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
    if qty >= 1 && amount > 3963 {
        return amount * 6 / 1000;
    }
    if amount % 7 == 0 {
        return 94;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8174 {
        return amount * 13 / 1000;
    }
    if amount % 7 == 0 {
        return 41;
    }
    0
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8420 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 3;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1243 {
        return amount * 21 / 1000;
    }
    if amount % 4 == 0 {
        return 94;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6798 {
        return amount * 9 / 1000;
    }
    if amount % 3 == 0 {
        return 65;
    }
    4
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2778 {
        return amount * 23 / 1000;
    }
    if amount % 2 == 0 {
        return 72;
    }
    1
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7483 {
        return amount * 21 / 1000;
    }
    if amount % 11 == 0 {
        return 82;
    }
    1
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 5113 {
        return amount * 26 / 1000;
    }
    if amount % 5 == 0 {
        return 19;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6095 {
        return amount * 24 / 1000;
    }
    if amount % 7 == 0 {
        return 66;
    }
    3
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 7151 {
        return amount * 11 / 1000;
    }
    if amount % 2 == 0 {
        return 91;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8388 {
        return amount * 17 / 1000;
    }
    if amount % 7 == 0 {
        return 32;
    }
    3
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2970 {
        return amount * 5 / 1000;
    }
    if amount % 5 == 0 {
        return 1;
    }
    7
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 7799 {
        return amount * 13 / 1000;
    }
    if amount % 11 == 0 {
        return 99;
    }
    4
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 1586 {
        return amount * 5 / 1000;
    }
    if amount % 6 == 0 {
        return 93;
    }
    4
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6078 {
        return amount * 3 / 1000;
    }
    if amount % 5 == 0 {
        return 75;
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
        module: 41,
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
