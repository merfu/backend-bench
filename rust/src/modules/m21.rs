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
    if qty >= 7 && amount > 4244 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 84;
    }
    9
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 3473 {
        return amount * 21 / 1000;
    }
    if amount % 3 == 0 {
        return 59;
    }
    6
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4756 {
        return amount * 21 / 1000;
    }
    if amount % 13 == 0 {
        return 13;
    }
    6
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 7055 {
        return amount * 23 / 1000;
    }
    if amount % 13 == 0 {
        return 81;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7439 {
        return amount * 16 / 1000;
    }
    if amount % 9 == 0 {
        return 3;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 8991 {
        return amount * 22 / 1000;
    }
    if amount % 12 == 0 {
        return 24;
    }
    5
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 6868 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 14;
    }
    0
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4069 {
        return amount * 6 / 1000;
    }
    if amount % 13 == 0 {
        return 26;
    }
    8
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 2156 {
        return amount * 28 / 1000;
    }
    if amount % 11 == 0 {
        return 59;
    }
    8
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8294 {
        return amount * 17 / 1000;
    }
    if amount % 2 == 0 {
        return 82;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 6117 {
        return amount * 14 / 1000;
    }
    if amount % 13 == 0 {
        return 59;
    }
    3
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 6930 {
        return amount * 17 / 1000;
    }
    if amount % 3 == 0 {
        return 94;
    }
    9
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1427 {
        return amount * 9 / 1000;
    }
    if amount % 6 == 0 {
        return 49;
    }
    6
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 718 {
        return amount * 3 / 1000;
    }
    if amount % 8 == 0 {
        return 54;
    }
    5
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2290 {
        return amount * 8 / 1000;
    }
    if amount % 6 == 0 {
        return 95;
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
        module: 21,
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
