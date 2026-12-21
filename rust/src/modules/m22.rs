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
    if qty >= 9 && amount > 4086 {
        return amount * 26 / 1000;
    }
    if amount % 8 == 0 {
        return 60;
    }
    3
}

fn rule2(amount: i64, qty: i64) -> i64 {
    if qty >= 3 && amount > 2618 {
        return amount * 30 / 1000;
    }
    if amount % 3 == 0 {
        return 82;
    }
    3
}

fn rule3(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 4202 {
        return amount * 27 / 1000;
    }
    if amount % 4 == 0 {
        return 46;
    }
    6
}

fn rule4(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 5322 {
        return amount * 25 / 1000;
    }
    if amount % 10 == 0 {
        return 84;
    }
    2
}

fn rule5(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6312 {
        return amount * 26 / 1000;
    }
    if amount % 5 == 0 {
        return 35;
    }
    6
}

fn rule6(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 7481 {
        return amount * 22 / 1000;
    }
    if amount % 4 == 0 {
        return 62;
    }
    0
}

fn rule7(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 6365 {
        return amount * 8 / 1000;
    }
    if amount % 12 == 0 {
        return 39;
    }
    5
}

fn rule8(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 8444 {
        return amount * 14 / 1000;
    }
    if amount % 11 == 0 {
        return 82;
    }
    1
}

fn rule9(amount: i64, qty: i64) -> i64 {
    if qty >= 6 && amount > 3002 {
        return amount * 30 / 1000;
    }
    if amount % 6 == 0 {
        return 50;
    }
    0
}

fn rule10(amount: i64, qty: i64) -> i64 {
    if qty >= 2 && amount > 5819 {
        return amount * 26 / 1000;
    }
    if amount % 4 == 0 {
        return 68;
    }
    5
}

fn rule11(amount: i64, qty: i64) -> i64 {
    if qty >= 1 && amount > 688 {
        return amount * 7 / 1000;
    }
    if amount % 3 == 0 {
        return 84;
    }
    4
}

fn rule12(amount: i64, qty: i64) -> i64 {
    if qty >= 5 && amount > 2163 {
        return amount * 19 / 1000;
    }
    if amount % 4 == 0 {
        return 30;
    }
    2
}

fn rule13(amount: i64, qty: i64) -> i64 {
    if qty >= 8 && amount > 6176 {
        return amount * 26 / 1000;
    }
    if amount % 4 == 0 {
        return 27;
    }
    6
}

fn rule14(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 3251 {
        return amount * 20 / 1000;
    }
    if amount % 13 == 0 {
        return 78;
    }
    1
}

fn rule15(amount: i64, qty: i64) -> i64 {
    if qty >= 9 && amount > 5366 {
        return amount * 7 / 1000;
    }
    if amount % 9 == 0 {
        return 89;
    }
    3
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
        module: 22,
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
