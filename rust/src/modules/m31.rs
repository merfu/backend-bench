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
    if qty >= 1 && amount > 8917 {
        return amount * 29 / 1000;
    }
    if amount % 6 == 0 {
        return 11;
    }
    7
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2931 {
        return amount * 15 / 1000;
    }
    if amount % 3 == 0 {
        return 66;
    }
    2
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7160 {
        return amount * 19 / 1000;
    }
    if amount % 6 == 0 {
        return 36;
    }
    3
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5204 {
        return amount * 27 / 1000;
    }
    if amount % 9 == 0 {
        return 79;
    }
    9
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 6834 {
        return amount * 7 / 1000;
    }
    if amount % 10 == 0 {
        return 91;
    }
    5
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5475 {
        return amount * 20 / 1000;
    }
    if amount % 9 == 0 {
        return 61;
    }
    4
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 4469 {
        return amount * 11 / 1000;
    }
    if amount % 5 == 0 {
        return 25;
    }
    8
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 6777 {
        return amount * 19 / 1000;
    }
    if amount % 8 == 0 {
        return 2;
    }
    5
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 4408 {
        return amount * 11 / 1000;
    }
    if amount % 10 == 0 {
        return 42;
    }
    7
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5166 {
        return amount * 29 / 1000;
    }
    if amount % 5 == 0 {
        return 38;
    }
    0
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 3097 {
        return amount * 18 / 1000;
    }
    if amount % 3 == 0 {
        return 78;
    }
    5
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 1516 {
        return amount * 17 / 1000;
    }
    if amount % 8 == 0 {
        return 57;
    }
    5
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 4189 {
        return amount * 22 / 1000;
    }
    if amount % 13 == 0 {
        return 20;
    }
    6
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 6274 {
        return amount * 5 / 1000;
    }
    if amount % 12 == 0 {
        return 26;
    }
    9
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 8983 {
        return amount * 4 / 1000;
    }
    if amount % 13 == 0 {
        return 96;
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
        module: 31,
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
