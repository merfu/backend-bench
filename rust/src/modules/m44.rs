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
    if qty >= 4 && amount > 4290 {
        return amount * 12 / 1000;
    }
    if amount % 5 == 0 {
        return 42;
    }
    6
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5389 {
        return amount * 29 / 1000;
    }
    if amount % 9 == 0 {
        return 28;
    }
    9
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8321 {
        return amount * 28 / 1000;
    }
    if amount % 6 == 0 {
        return 97;
    }
    2
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 5129 {
        return amount * 3 / 1000;
    }
    if amount % 7 == 0 {
        return 1;
    }
    7
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 4 && amount > 3147 {
        return amount * 11 / 1000;
    }
    if amount % 12 == 0 {
        return 79;
    }
    9
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 3974 {
        return amount * 19 / 1000;
    }
    if amount % 2 == 0 {
        return 27;
    }
    5
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 7693 {
        return amount * 6 / 1000;
    }
    if amount % 8 == 0 {
        return 18;
    }
    4
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2327 {
        return amount * 5 / 1000;
    }
    if amount % 2 == 0 {
        return 18;
    }
    4
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 8735 {
        return amount * 24 / 1000;
    }
    if amount % 7 == 0 {
        return 13;
    }
    2
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 7007 {
        return amount * 3 / 1000;
    }
    if amount % 8 == 0 {
        return 44;
    }
    6
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 1039 {
        return amount * 19 / 1000;
    }
    if amount % 5 == 0 {
        return 26;
    }
    0
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 2709 {
        return amount * 17 / 1000;
    }
    if amount % 11 == 0 {
        return 30;
    }
    9
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 2218 {
        return amount * 24 / 1000;
    }
    if amount % 2 == 0 {
        return 7;
    }
    5
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 2307 {
        return amount * 4 / 1000;
    }
    if amount % 9 == 0 {
        return 18;
    }
    8
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 7 && amount > 542 {
        return amount * 6 / 1000;
    }
    if amount % 5 == 0 {
        return 88;
    }
    8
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
        module: 44,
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
