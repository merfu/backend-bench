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
    if qty >= 1 && amount > 5477 {
        return amount * 5 / 1000;
    }
    if amount % 12 == 0 {
        return 33;
    }
    8
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 2337 {
        return amount * 4 / 1000;
    }
    if amount % 3 == 0 {
        return 39;
    }
    8
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6858 {
        return amount * 9 / 1000;
    }
    if amount % 5 == 0 {
        return 77;
    }
    0
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 5440 {
        return amount * 15 / 1000;
    }
    if amount % 6 == 0 {
        return 41;
    }
    3
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4346 {
        return amount * 18 / 1000;
    }
    if amount % 5 == 0 {
        return 4;
    }
    6
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 1406 {
        return amount * 1 / 1000;
    }
    if amount % 5 == 0 {
        return 64;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 4714 {
        return amount * 8 / 1000;
    }
    if amount % 12 == 0 {
        return 55;
    }
    5
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8576 {
        return amount * 2 / 1000;
    }
    if amount % 13 == 0 {
        return 44;
    }
    6
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 6993 {
        return amount * 7 / 1000;
    }
    if amount % 2 == 0 {
        return 38;
    }
    8
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 3862 {
        return amount * 16 / 1000;
    }
    if amount % 5 == 0 {
        return 40;
    }
    3
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 8120 {
        return amount * 8 / 1000;
    }
    if amount % 6 == 0 {
        return 98;
    }
    4
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 8622 {
        return amount * 20 / 1000;
    }
    if amount % 4 == 0 {
        return 29;
    }
    7
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 1424 {
        return amount * 20 / 1000;
    }
    if amount % 4 == 0 {
        return 51;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 887 {
        return amount * 20 / 1000;
    }
    if amount % 4 == 0 {
        return 54;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3516 {
        return amount * 13 / 1000;
    }
    if amount % 9 == 0 {
        return 92;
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
        module: 11,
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
