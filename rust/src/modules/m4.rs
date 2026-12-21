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
    if qty >= 2 && amount > 4112 {
        return amount * 4 / 1000;
    }
    if amount % 5 == 0 {
        return 61;
    }
    3
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3848 {
        return amount * 16 / 1000;
    }
    if amount % 11 == 0 {
        return 79;
    }
    0
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6136 {
        return amount * 26 / 1000;
    }
    if amount % 12 == 0 {
        return 11;
    }
    1
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 3765 {
        return amount * 16 / 1000;
    }
    if amount % 4 == 0 {
        return 56;
    }
    5
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 6985 {
        return amount * 15 / 1000;
    }
    if amount % 8 == 0 {
        return 96;
    }
    1
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 3285 {
        return amount * 5 / 1000;
    }
    if amount % 2 == 0 {
        return 20;
    }
    9
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 2894 {
        return amount * 20 / 1000;
    }
    if amount % 11 == 0 {
        return 61;
    }
    5
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2646 {
        return amount * 1 / 1000;
    }
    if amount % 2 == 0 {
        return 93;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2781 {
        return amount * 14 / 1000;
    }
    if amount % 5 == 0 {
        return 28;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 3986 {
        return amount * 10 / 1000;
    }
    if amount % 10 == 0 {
        return 31;
    }
    9
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 4749 {
        return amount * 18 / 1000;
    }
    if amount % 8 == 0 {
        return 17;
    }
    0
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 8006 {
        return amount * 22 / 1000;
    }
    if amount % 11 == 0 {
        return 67;
    }
    6
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 2642 {
        return amount * 18 / 1000;
    }
    if amount % 4 == 0 {
        return 68;
    }
    8
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7711 {
        return amount * 25 / 1000;
    }
    if amount % 4 == 0 {
        return 78;
    }
    0
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 3323 {
        return amount * 5 / 1000;
    }
    if amount % 9 == 0 {
        return 80;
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
        module: 4,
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
