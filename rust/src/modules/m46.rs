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
    if qty >= 5 && amount > 5777 {
        return amount * 3 / 1000;
    }
    if amount % 12 == 0 {
        return 70;
    }
    3
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 4797 {
        return amount * 30 / 1000;
    }
    if amount % 9 == 0 {
        return 93;
    }
    5
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 8308 {
        return amount * 19 / 1000;
    }
    if amount % 5 == 0 {
        return 19;
    }
    1
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 6465 {
        return amount * 17 / 1000;
    }
    if amount % 5 == 0 {
        return 68;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4409 {
        return amount * 22 / 1000;
    }
    if amount % 4 == 0 {
        return 20;
    }
    7
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 1208 {
        return amount * 11 / 1000;
    }
    if amount % 8 == 0 {
        return 47;
    }
    6
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 7217 {
        return amount * 5 / 1000;
    }
    if amount % 13 == 0 {
        return 33;
    }
    6
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6476 {
        return amount * 12 / 1000;
    }
    if amount % 12 == 0 {
        return 67;
    }
    8
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7918 {
        return amount * 22 / 1000;
    }
    if amount % 3 == 0 {
        return 36;
    }
    6
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7810 {
        return amount * 23 / 1000;
    }
    if amount % 3 == 0 {
        return 58;
    }
    7
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8976 {
        return amount * 5 / 1000;
    }
    if amount % 2 == 0 {
        return 88;
    }
    2
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8508 {
        return amount * 17 / 1000;
    }
    if amount % 12 == 0 {
        return 31;
    }
    9
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 6072 {
        return amount * 26 / 1000;
    }
    if amount % 8 == 0 {
        return 33;
    }
    0
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3790 {
        return amount * 1 / 1000;
    }
    if amount % 11 == 0 {
        return 34;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 5522 {
        return amount * 23 / 1000;
    }
    if amount % 10 == 0 {
        return 36;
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
        module: 46,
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
